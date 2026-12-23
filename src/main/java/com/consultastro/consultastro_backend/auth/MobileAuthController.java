package com.consultastro.consultastro_backend.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sign-in for the phone app: the same accounts, sessions and rules as the website, but the refresh token travels in the body
 * because the app keeps it in the phone's keystore. These endpoints never read or set a cookie, so a script on the website
 * cannot use them to turn its HttpOnly cookie into a readable token. Customers only: the owner uses the dashboard.
 */
@RestController
@RequestMapping("/api/v1/auth/mobile")
@RequiredArgsConstructor
public class MobileAuthController {

    private final AuthService auth;

    public record Token(@NotBlank @Size(max = 200) String refreshToken) {
    }

    @PostMapping("/register")
    ResponseEntity<?> register(@Valid @RequestBody AuthController.Register r, HttpServletRequest rq) {
        return reply(auth.register(r.email(), r.password(), r.fullName(), r.phone(), r.language(), rq));
    }

    @PostMapping("/login")
    ResponseEntity<?> login(@Valid @RequestBody AuthController.Login r, HttpServletRequest rq) {
        return reply(auth.login(r.email(), r.password(), r.code(), false, rq));
    }

    @PostMapping("/refresh")
    ResponseEntity<?> refresh(@Valid @RequestBody Token t) {
        return reply(auth.refresh(t.refreshToken(), false));
    }

    @PostMapping("/logout")
    void logout(@Valid @RequestBody Token t) {
        auth.logout(t.refreshToken());
    }

    private static ResponseEntity<?> reply(AuthService.Session s) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("accessToken", s.accessToken());
        out.put("refreshToken", s.refreshToken()); // null just after a renewal whose answer was lost: the phone keeps the one it has
        out.put("user", s.user());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(out);
    }
}
