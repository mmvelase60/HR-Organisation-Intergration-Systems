package za.co.sita.hcm.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final HcmUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    @Value("${hcm.security.jwt.issuer:hcm-api}")
    private String issuer;

    @Value("${hcm.security.jwt.audience:hcm-portal}")
    private String audience;

    @Value("${hcm.security.jwt.expiration-minutes:30}")
    private long expirationMinutes;

    public LoginResponse login(LoginRequest request) {
        if (expirationMinutes < 1 || expirationMinutes > 1440) {
            throw new IllegalStateException("HCM_JWT_EXPIRATION_MINUTES must be between 1 and 1440");
        }
        HcmUser user = users.findByUsernameIgnoreCase(request.username().trim())
                .filter(HcmUser::isEnabled)
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));

        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(expirationMinutes, ChronoUnit.MINUTES);
        String scope = user.getRole() == HcmRole.ADMIN ? "HCM_READ HCM_WRITE" : "HCM_READ";
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getUsername())
                .audience(List.of(audience))
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("scope", scope)
                .claim("roles", List.of(user.getRole().name()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).keyId("hcm-jwt-hs256").build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new LoginResponse(token, "Bearer", expiresAt, user.getUsername());
    }
}
