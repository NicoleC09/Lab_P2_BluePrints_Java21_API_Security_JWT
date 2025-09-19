package co.edu.eci.blueprints.auth;

import co.edu.eci.blueprints.security.RsaKeyProperties;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TokenService {
    private final JwtEncoder encoder;
    private final RsaKeyProperties props;

    public TokenService(JwtEncoder encoder, RsaKeyProperties props) {
        this.encoder = encoder;
        this.props = props;
    }

    public String createToken(String subject, String scope, long ttlSeconds) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(ttlSeconds);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(props.getIssuer())
                .issuedAt(now)
                .expiresAt(exp)
                .subject(subject)
                .claim("scope", scope)
                .build();

        JwsHeader jws = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return encoder.encode(JwtEncoderParameters.from(jws, claims)).getTokenValue();
    }

    public long defaultTtlSeconds() {
        return java.util.Optional.ofNullable(props.getTokenTtlSeconds())
                .map(Integer::longValue)
                .orElse(3600L);
    }
}
