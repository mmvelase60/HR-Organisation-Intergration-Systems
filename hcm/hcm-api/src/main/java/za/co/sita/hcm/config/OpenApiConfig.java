package za.co.sita.hcm.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(security = {
        @SecurityRequirement(name = "HcmApiKey"),
        @SecurityRequirement(name = "HcmJwt")
})
@SecurityScheme(name = "HcmApiKey", type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.HEADER, paramName = "X-API-Key",
        description = "Use the HCM read key for GET requests or the HCM write key for write requests.")
@SecurityScheme(name = "HcmJwt", type = SecuritySchemeType.HTTP,
        scheme = "bearer", bearerFormat = "JWT",
        description = "Sign in at POST /api/v1/auth/login and paste the returned JWT.")
public class OpenApiConfig {
}
