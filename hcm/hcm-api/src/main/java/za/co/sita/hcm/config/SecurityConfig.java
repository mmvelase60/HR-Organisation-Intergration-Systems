package za.co.sita.hcm.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.net.URI;
import java.util.Base64;
import java.util.List;

@Configuration
public class SecurityConfig {
    @Bean
    UserDetailsService noInteractiveUserAccounts() {
        return username -> {
            throw new UsernameNotFoundException("Interactive username/password sign-in is disabled");
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ApiKeyAuthenticationFilter apiKeyAuthenticationFilter,
            @Value("${hcm.security.swagger.enabled:false}") boolean swaggerEnabled,
            @Value("${hcm.security.require-https:false}") boolean requireHttps,
            @Value("${hcm.security.oauth2.enabled:false}") boolean oauth2Enabled
    ) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) ->
                                writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "A valid X-API-Key or OAuth 2.0 bearer token is required"))
                        .accessDeniedHandler((request, response, exception) ->
                                writeError(response, HttpServletResponse.SC_FORBIDDEN, "The credential does not have permission for this operation")))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").access((authentication, context) ->
                                new org.springframework.security.authorization.AuthorizationDecision(
                                        swaggerEnabled && hasScope(authentication.get(), "SCOPE_HCM_WRITE")))
                        .requestMatchers(HttpMethod.GET, "/api/v1/**").hasAnyAuthority("SCOPE_HCM_READ", "SCOPE_HCM_WRITE")
                        .requestMatchers(HttpMethod.HEAD, "/api/v1/**").hasAnyAuthority("SCOPE_HCM_READ", "SCOPE_HCM_WRITE")
                        .requestMatchers(HttpMethod.POST, "/api/v1/**").hasAuthority("SCOPE_HCM_WRITE")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/**").hasAuthority("SCOPE_HCM_WRITE")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/**").hasAuthority("SCOPE_HCM_WRITE")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/**").hasAuthority("SCOPE_HCM_WRITE")
                        .anyRequest().denyAll())
                .addFilterBefore(apiKeyAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        if (oauth2Enabled) {
            http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        }

        if (requireHttps) {
            http.requiresChannel(channel -> channel.requestMatchers("/api/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").requiresSecure());
        }

        return http.build();
    }

    @Bean
    ApiKeyAuthenticationFilter apiKeyAuthenticationFilter(
            @Value("${hcm.security.api-keys.read-only:}") String readOnlyKey,
            @Value("${hcm.security.api-keys.read-write:}") String readWriteKey,
            @Value("${hcm.security.oauth2.enabled:false}") boolean oauth2Enabled
    ) {
        return new ApiKeyAuthenticationFilter(readOnlyKey, readWriteKey, oauth2Enabled);
    }

    @Bean
    @ConditionalOnProperty(prefix = "hcm.security.oauth2", name = "enabled", havingValue = "true")
    JwtDecoder jwtDecoder(
            @Value("${hcm.security.oauth2.issuer-uri}") String issuerUri,
            @Value("${hcm.security.oauth2.jwk-set-uri}") String jwkSetUri,
            @Value("${hcm.security.oauth2.audience}") String audience
    ) {
        if (!"https".equalsIgnoreCase(URI.create(issuerUri).getScheme())
                || !"https".equalsIgnoreCase(URI.create(jwkSetUri).getScheme())) {
            throw new IllegalStateException("OAuth issuer and JWKS URLs must use HTTPS");
        }
        if (audience.isBlank()) {
            throw new IllegalStateException("Configure HCM_OAUTH_AUDIENCE before enabling OAuth 2.0");
        }

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri)
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
        OAuth2TokenValidator<Jwt> audienceValidator = jwt -> jwt.getAudience().contains(audience)
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Token audience is invalid", null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuerUri), audienceValidator));
        return decoder;
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${hcm.security.cors.allowed-origins:http://localhost:4200}") List<String> allowedOrigins
    ) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Accept", "Authorization", "Content-Type", "X-API-Key"));
        configuration.setExposedHeaders(List.of("WWW-Authenticate"));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

    private static void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"status\":%d,\"error\":\"%s\"}".formatted(status, message));
    }

    private static boolean hasScope(Authentication authentication, String scope) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(scope));
    }

    static final class ApiKeyAuthenticationFilter extends OncePerRequestFilter {
        private static final int MINIMUM_KEY_BYTES = 32;
        private final byte[] readOnlyKey;
        private final byte[] readWriteKey;

        ApiKeyAuthenticationFilter(String readOnlyKey, String readWriteKey, boolean oauth2Enabled) {
            this.readOnlyKey = normalized(readOnlyKey);
            this.readWriteKey = normalized(readWriteKey);
            if (this.readOnlyKey.length == 0 && this.readWriteKey.length == 0 && !oauth2Enabled) {
                throw new IllegalStateException("Configure OAuth 2.0 JWT validation or at least one HCM API key before starting the HCM API");
            }
            if ((this.readOnlyKey.length > 0 && this.readOnlyKey.length < MINIMUM_KEY_BYTES)
                    || (this.readWriteKey.length > 0 && this.readWriteKey.length < MINIMUM_KEY_BYTES)) {
                throw new IllegalStateException("Configured HCM API keys must contain at least 32 bytes of secret material");
            }
            if (this.readOnlyKey.length > 0 && this.readWriteKey.length > 0 && MessageDigest.isEqual(this.readOnlyKey, this.readWriteKey)) {
                throw new IllegalStateException("HCM_READ_KEY and HCM_WRITE_KEY must be different values");
            }
        }

        @Override
        protected void doFilterInternal(jakarta.servlet.http.HttpServletRequest request,
                                        HttpServletResponse response,
                                        jakarta.servlet.FilterChain filterChain) throws IOException, jakarta.servlet.ServletException {
            String provided = request.getHeader("X-API-Key");
            if (provided != null && !provided.isBlank()) {
                byte[] candidate = provided.trim().getBytes(StandardCharsets.UTF_8);
                boolean writeKey = matches(candidate, readWriteKey);
                boolean readKey = matches(candidate, readOnlyKey);
                if (writeKey) {
                    authenticate("hcm-api-key", "SCOPE_HCM_READ", "SCOPE_HCM_WRITE");
                } else if (readKey) {
                    authenticate("hcm-read-key", "SCOPE_HCM_READ");
                }
            }
            filterChain.doFilter(request, response);
        }

        private static void authenticate(String principal, String... scopes) {
            var authorities = java.util.Arrays.stream(scopes).map(SimpleGrantedAuthority::new).toList();
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(principal, null, authorities));
        }

        private static byte[] normalized(String key) {
            if (key == null || key.isBlank()) return new byte[0];
            String value = key.trim();
            if (value.startsWith("base64:")) {
                try {
                    return Base64.getDecoder().decode(value.substring("base64:".length()));
                } catch (IllegalArgumentException exception) {
                    throw new IllegalStateException("HCM API key has an invalid base64: value", exception);
                }
            }
            return value.getBytes(StandardCharsets.UTF_8);
        }

        private static boolean matches(byte[] candidate, byte[] configured) {
            return configured.length > 0 && candidate.length > 0 && MessageDigest.isEqual(candidate, configured);
        }
    }
}
