package com.consultastro.consultastro_backend.notification;

import com.consultastro.consultastro_backend.common.AppProperties;
import com.consultastro.consultastro_backend.common.Db;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Outbox: rows are written in the business transaction and sent afterwards, so a rollback never sends anything. */
@Slf4j
@Service
public class Notifier {

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy 'at' h:mm a 'IST'", Locale.ENGLISH).withZone(ZoneId.of("Asia/Kolkata"));
    private final Db db;
    private final AppProperties app;
    private final RestClient http;

    public Notifier(Db db, AppProperties app) {
        this.db = db;
        this.app = app;
        var f = new JdkClientHttpRequestFactory();
        f.setReadTimeout(Duration.ofSeconds(15));
        this.http = RestClient.builder().requestFactory(f).build();
    }

    public void booking(String code, long bookingId, Map<String, String> extra) {
        var b = db.one("SELECT full_name, email, phone, service_name, starts_at FROM bookings WHERE id = ?", bookingId).orElseThrow();
        Map<String, String> v = new HashMap<>(extra);
        v.put("bookingId", Long.toString(bookingId));
        v.put("name", (String) b.get("fullName"));
        v.put("service", (String) b.get("serviceName"));
        v.put("when", b.get("startsAt") == null ? "We will contact you to arrange the time." : "Time: " + WHEN.format((Instant) b.get("startsAt")));
        for (var t : db.list("SELECT channel, subject, body FROM notification_templates WHERE code = ? AND enabled = 1", code)) {
            boolean email = "EMAIL".equals(t.get("channel"));
            db.update("INSERT INTO notifications (code, channel, recipient, subject, body, booking_id) VALUES (?,?,?,?,?,?)", code, t.get("channel"),
                    email ? b.get("email") : ((String) b.get("phone")).replaceAll("[^0-9]", ""), fill((String) t.get("subject"), v), fill((String) t.get("body"), v), bookingId);
        }
    }

    /** For messages that carry a secret link: sent straight away, and the log keeps no copy of the body. */
    public void sendPrivate(String code, String email, Map<String, String> values) {
        var t = db.one("SELECT subject, body FROM notification_templates WHERE code = ? AND channel = 'EMAIL'", code).orElseThrow();
        String subject = fill((String) t.get("subject"), values), body = fill((String) t.get("body"), values);
        long id = db.insert("INSERT INTO notifications (code, channel, recipient, subject, body, status) VALUES (?,'EMAIL',?,?,'(hidden: contains a private link)','SENDING')", code, email, subject);
        Thread.ofVirtual().start(() -> {
            try {
                if (!app.resend().ready()) throw new IllegalStateException("Email is not configured");
                email(email, subject, body);
                db.update("UPDATE notifications SET status = 'SENT', sent_at = UTC_TIMESTAMP(3), attempts = 1 WHERE id = ?", id);
            } catch (Exception e) {
                log.warn("{} email failed: {}", code, e.getMessage());
                db.update("UPDATE notifications SET status = 'FAILED', error = ?, attempts = 1 WHERE id = ?", cut(e.getMessage()), id);
            }
        });
    }

    @Scheduled(fixedDelay = 15_000, initialDelay = 15_000)
    public void deliver() {
        for (var n : db.list("SELECT * FROM notifications WHERE status = 'PENDING' ORDER BY id LIMIT 50")) {
            if (db.update("UPDATE notifications SET status = 'SENDING', attempts = attempts + 1 WHERE id = ? AND status = 'PENDING'", n.get("id")) == 0) continue;
            boolean email = "EMAIL".equals(n.get("channel"));
            if (email ? !app.resend().ready() : !app.whatsapp().ready()) {
                db.update("UPDATE notifications SET status = 'SKIPPED', error = ? WHERE id = ?", (email ? "Email" : "WhatsApp") + " is not configured", n.get("id"));
                continue;
            }
            try {
                if (email) email((String) n.get("recipient"), (String) n.get("subject"), (String) n.get("body"));
                else whatsapp((String) n.get("recipient"), (String) n.get("subject"), (String) n.get("body"));
                db.update("UPDATE notifications SET status = 'SENT', sent_at = UTC_TIMESTAMP(3), error = NULL WHERE id = ?", n.get("id"));
            } catch (Exception e) {
                log.warn("Notification {} failed: {}", n.get("id"), e.getMessage());
                db.update("UPDATE notifications SET status = IF(attempts >= 3, 'FAILED', 'PENDING'), error = ? WHERE id = ?", cut(e.getMessage()), n.get("id"));
            }
        }
    }

    private void email(String to, String subject, String body) {
        http.post().uri(app.resend().baseUrl() + "/emails").header(HttpHeaders.AUTHORIZATION, "Bearer " + app.resend().apiKey()).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("from", app.resend().from(), "to", List.of(to), "subject", subject, "text", body)).retrieve().toBodilessEntity();
    }

    /** WhatsApp only allows templates Meta has approved. Subject holds the approved name, body the parameters separated by "|". */
    private void whatsapp(String to, String template, String params) {
        var values = Arrays.stream(params.split("\\|")).map(p -> Map.of("type", "text", "text", p)).toList();
        http.post().uri(app.whatsapp().baseUrl() + "/" + app.whatsapp().phoneId() + "/messages").header(HttpHeaders.AUTHORIZATION, "Bearer " + app.whatsapp().token()).contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("messaging_product", "whatsapp", "to", to, "type", "template", "template", Map.of("name", template, "language", Map.of("code", "en"), "components", List.of(Map.of("type", "body", "parameters", values)))))
                .retrieve().toBodilessEntity();
    }

    static String fill(String text, Map<String, String> v) {
        if (text == null) return null;
        for (var e : v.entrySet()) text = text.replace("{{" + e.getKey() + "}}", e.getValue());
        return text.replaceAll("\\{\\{\\w+}}", "");
    }

    private static String cut(String s) {
        return s == null ? "Unknown error" : s.substring(0, Math.min(250, s.length()));
    }
}
