package za.co.sita.asset_management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;
@Configuration public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean UserDetailsService userDetailsService(@Value("${app.security.username:}") String username,
            @Value("${app.security.password:}") String password, PasswordEncoder encoder){
        if(username.isBlank() || password.length()<16) throw new IllegalStateException("Configure ASSET_API_USERNAME and ASSET_API_PASSWORD (at least 16 characters)");
        return new InMemoryUserDetailsManager(User.withUsername(username).password(encoder.encode(password)).roles("SERVICE").build());
    }
    @Bean SecurityFilterChain security(HttpSecurity http, @Value("${app.security.swagger-enabled:false}") boolean swaggerEnabled)throws Exception {
        http.csrf(c->c.disable()).cors(c->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(Customizer.withDefaults()).authorizeHttpRequests(a->a
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").access((auth, context)->
                                new org.springframework.security.authorization.AuthorizationDecision(swaggerEnabled))
                        .anyRequest().authenticated()); return http.build();
    }
    @Bean CorsConfigurationSource cors(){ CorsConfiguration c=new CorsConfiguration(); c.setAllowedOrigins(List.of("http://localhost:4200")); c.setAllowedMethods(List.of("GET","POST","PATCH","PUT","DELETE","OPTIONS")); c.setAllowedHeaders(List.of("*")); UrlBasedCorsConfigurationSource s=new UrlBasedCorsConfigurationSource(); s.registerCorsConfiguration("/**",c); return s; }
}

