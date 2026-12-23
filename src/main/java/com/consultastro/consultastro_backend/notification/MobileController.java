package com.consultastro.consultastro_backend.notification;

import com.consultastro.consultastro_backend.auth.AuthUser;
import com.consultastro.consultastro_backend.common.Audit;
import com.consultastro.consultastro_backend.common.Db;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** What only the phone app needs: its push address, its notification list, and a place to report crashes. */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MobileController {

    private static final int DEVICES = 10;
    private final Db db;
    private final Audit audit;

    public record Device(@NotNull @Pattern(regexp = "Expo(nent)?PushToken\\[[A-Za-z0-9_-]{10,120}]", message = "is not a push token") String token,
                         @NotNull @Pattern(regexp = "ios|android") String platform, @Pattern(regexp = "en|hi") String language) {
    }

    public record Announcement(@NotBlank @Size(max = 80) String title, @NotBlank @Size(max = 400) String body) {
    }

    public record AppError(@NotBlank @Size(max = 80) String where, @NotBlank @Size(max = 500) String message, @Size(max = 4000) String stack, @Size(max = 60) String platform, @Size(max = 60) String version) {
    }

    @PostMapping("/me/devices")
    @Transactional
    public void register(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody Device d) {
        db.update("INSERT INTO push_devices (token, user_id, platform, language) VALUES (?,?,?,?) ON DUPLICATE KEY UPDATE user_id = VALUES(user_id), platform = VALUES(platform), language = VALUES(language), updated_at = UTC_TIMESTAMP(3)",
                d.token(), me.id(), d.platform(), d.language() == null ? "en" : d.language());
        var old = db.list("SELECT token FROM push_devices WHERE user_id = ? ORDER BY updated_at DESC, token LIMIT 100 OFFSET ?", me.id(), DEVICES);
        for (var o : old) db.update("DELETE FROM push_devices WHERE token = ?", o.get("token"));
    }

    @DeleteMapping("/me/devices")
    public void forget(@AuthenticationPrincipal AuthUser me, @RequestParam String token) {
        db.update("DELETE FROM push_devices WHERE token = ? AND user_id = ?", token, me.id());
    }

    /** Announcements sent before someone joined are not news to them. */
    @GetMapping("/me/notifications")
    public List<Map<String, Object>> mine(@AuthenticationPrincipal AuthUser me) {
        return db.list("SELECT n.id, n.code, n.subject, n.body, n.booking_id, n.created_at FROM notifications n JOIN users u ON u.id = ? WHERE n.channel = 'PUSH' AND (n.recipient = ? OR n.recipient = ? AND n.created_at >= u.created_at) ORDER BY n.id DESC LIMIT 50",
                me.id(), Push.user(me.id()), Push.EVERYONE);
    }

    @GetMapping("/admin/announcements/audience")
    public Map<String, Object> audience() {
        return Map.of("phones", db.count("SELECT COUNT(*) FROM push_devices"));
    }

    @PostMapping("/admin/announcements")
    @Transactional
    public Map<String, Object> announce(@Valid @RequestBody Announcement a) {
        long id = db.insert("INSERT INTO notifications (code, channel, recipient, subject, body) VALUES ('ANNOUNCEMENT','PUSH',?,?,?)", Push.EVERYONE, a.title().trim(), a.body().trim());
        audit.log("ANNOUNCEMENT_SENT", "notification", id, null, Map.of("title", a.title(), "body", a.body()));
        return Map.of("id", id);
    }

    /** Written to the server log only. Line breaks are removed so that a report cannot imitate other log lines. */
    @PostMapping("/public/app-error")
    public void appError(@Valid @RequestBody AppError e) {
        log.warn("App error in {} on {} {}: {} | {}", line(e.where()), line(e.platform()), line(e.version()), line(e.message()), line(e.stack()));
    }

    private static String line(String s) {
        return s == null ? "-" : s.replaceAll("\\p{Cntrl}+", " > ");
    }
}
