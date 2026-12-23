package com.consultastro.consultastro_backend.notification;

import com.consultastro.consultastro_backend.common.Db;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Delivers to phones through Expo's push service, which passes messages on to Google and Apple. */
@Slf4j
@Component
public class Push {

    static final String EVERYONE = "all";
    private static final int BATCH = 100; // the most Expo accepts in one request

    private final Db db;
    private final RestClient http;
    private final String url;

    public Push(Db db, @Value("${app.push.url:https://exp.host/--/api/v2/push/send}") String url) {
        this.db = db;
        this.url = url;
        var f = new JdkClientHttpRequestFactory();
        f.setReadTimeout(Duration.ofSeconds(15));
        this.http = RestClient.builder().requestFactory(f).build();
    }

    static String user(long id) {
        return "user:" + id;
    }

    /** Returns how many phones accepted it. Zero means nobody it is meant for has a phone registered. */
    int send(String recipient, String code, String title, String body) {
        var phones = EVERYONE.equals(recipient) ? db.list("SELECT token FROM push_devices ORDER BY token")
                : db.list("SELECT token FROM push_devices WHERE user_id = ?", Long.parseLong(recipient.substring("user:".length())));
        int reached = 0;
        for (int from = 0; from < phones.size(); from += BATCH) {
            List<String> tokens = phones.subList(from, Math.min(from + BATCH, phones.size())).stream().map(p -> (String) p.get("token")).toList();
            List<Map<String, Object>> messages = new ArrayList<>();
            for (String to : tokens) messages.add(Map.of("to", to, "title", title == null ? "" : title, "body", body, "sound", "default", "priority", "high",
                    "channelId", "ANNOUNCEMENT".equals(code) ? "news" : "bookings", "data", Map.of("url", page(code))));
            JsonNode answer;
            try {
                answer = http.post().uri(url).contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).body(messages).retrieve().body(JsonNode.class);
            } catch (RestClientException e) {
                if (reached == 0) throw e; // nothing went out, so the outbox may safely try again
                log.warn("A push batch failed after {} phones were reached: {}", reached, e.getMessage()); // trying again would notify the others twice
                continue;
            }
            JsonNode tickets = answer.path("data");
            for (int i = 0; i < tickets.size() && i < tokens.size(); i++) {
                if ("ok".equals(tickets.get(i).path("status").asString(""))) reached++;
                else if ("DeviceNotRegistered".equals(tickets.get(i).at("/details/error").asString(""))) db.update("DELETE FROM push_devices WHERE token = ?", tokens.get(i)); // the app was removed
                else log.warn("A phone refused a push: {}", tickets.get(i).path("message").asString("unknown reason"));
            }
        }
        return reached;
    }

    /** The page the app opens when the message is tapped. */
    private static String page(String code) {
        return switch (code) {
            case "ANNOUNCEMENT" -> "/notifications";
            case "REPORT_READY" -> "/dashboard/reports";
            case "REFUND_PROCESSED" -> "/dashboard/payments";
            default -> "/bookings";
        };
    }
}
