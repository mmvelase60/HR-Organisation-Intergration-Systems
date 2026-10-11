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
        @SecurityRequirement(name = "HcmBearerToken")
})
@SecurityScheme(name = "HcmApiKey", type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.HEADER, paramName = "X-API-Key",
        description = "Use the HCM read key for GET requests or the HCM write key for write requests.")
@SecurityScheme(name = "HcmBearerToken", type = SecuritySchemeType.HTTP,
        scheme = "bearer", bearerFormat = "JWT",
        description = "Use a provider-issued OAuth 2.0 access token with HCM_READ or HCM_WRITE scope.")
public class OpenApiConfig {
}
