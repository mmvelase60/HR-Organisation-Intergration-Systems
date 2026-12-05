package za.co.sita.hcm.auth;

import java.time.Instant;

public record LoginResponse(String token, String tokenType, Instant expiresAt, String username) {
}
