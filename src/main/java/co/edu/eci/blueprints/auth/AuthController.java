package co.edu.eci.blueprints.auth;

import co.edu.eci.blueprints.security.InMemoryUserService;
import co.edu.eci.blueprints.security.RsaKeyProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtEncoder encoder;
    private final InMemoryUserService userService;
    private final RsaKeyProperties props;

    public AuthController(JwtEncoder encoder, InMemoryUserService userService, RsaKeyProperties props) {
        this.encoder = encoder;
        this.userService = userService;
        this.props = props;
    }

    public static class LoginRequest {
        private String username;
        private String password;
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
    public static class TokenResponse {
        private String access_token;
        private String token_type;
        private long expires_in;
        public TokenResponse(String access_token, String token_type, long expires_in) {
            this.access_token = access_token;
            this.token_type = token_type;
            this.expires_in = expires_in;
        }
        public String getAccess_token() { return access_token; }
        public String getToken_type() { return token_type; }
        public long getExpires_in() { return expires_in; }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        if (!userService.isValid(req.getUsername(), req.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "invalid_credentials"));
        }

        Instant now = Instant.now();
        long ttl = props.getTokenTtlSeconds() != null ? props.getTokenTtlSeconds().longValue() : 3600L;
        Instant exp = now.plusSeconds(ttl);

        String scope = userService.scopeFor(req.getUsername());

    JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer(props.getIssuer())
                .issuedAt(now)
                .expiresAt(exp)
                .subject(req.getUsername())
                .claim("scope", scope)
                .build();

    JwsHeader jws = JwsHeader.with(SignatureAlgorithm.RS256).build();
        String token = this.encoder.encode(JwtEncoderParameters.from(jws, claims)).getTokenValue();

        return ResponseEntity.ok(new TokenResponse(token, "Bearer", ttl));
    }
}
