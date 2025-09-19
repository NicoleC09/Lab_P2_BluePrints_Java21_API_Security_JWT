package co.edu.eci.blueprints.auth;

import co.edu.eci.blueprints.auth.dto.LoginRequest;
import co.edu.eci.blueprints.auth.dto.TokenResponse;
import co.edu.eci.blueprints.security.InMemoryUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {

    private final InMemoryUserService userService;
    private final TokenService tokenService;

    public AuthController(InMemoryUserService userService, TokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        if (!userService.isValid(req.username(), req.password())) {
            return ResponseEntity.status(401).body(Map.of("error", "invalid_credentials"));
        }

        long ttl = tokenService.defaultTtlSeconds();
        String scope = userService.scopeFor(req.username());
        String token = tokenService.createToken(req.username(), scope, ttl);
        return ResponseEntity.ok(new TokenResponse(token, "Bearer", ttl));
    }
}
