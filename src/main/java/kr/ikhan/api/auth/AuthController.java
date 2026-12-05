package kr.ikhan.api.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/admin/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AdminUserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}

    public record LoginResponse(String token, String email, String name, String role) {}

    public record Me(String email) {}

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest body) {
        AdminUser user = users.findByEmailIgnoreCase(body.email())
                .filter(u -> encoder.matches(body.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid credentials"));
        return new LoginResponse(jwt.issue(user), user.getEmail(), user.getName(), user.getRole());
    }

    @GetMapping("/me")
    public Me me(Authentication auth) {
        return new Me(auth.getName());
    }
}
