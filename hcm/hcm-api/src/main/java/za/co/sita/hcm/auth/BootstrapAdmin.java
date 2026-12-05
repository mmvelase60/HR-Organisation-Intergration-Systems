package za.co.sita.hcm.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class BootstrapAdmin {
    @Bean
    CommandLineRunner createBootstrapAdmin(
            HcmUserRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${hcm.security.bootstrap.username:}") String configuredUsername,
            @Value("${hcm.security.bootstrap.password:}") String configuredPassword
    ) {
        return args -> {
            String username = configuredUsername == null ? "" : configuredUsername.trim();
            String password = configuredPassword == null ? "" : configuredPassword;
            if (username.isEmpty() && password.isEmpty()) return;
            if (username.isEmpty() || password.isEmpty()) {
                throw new IllegalStateException("Set both HCM_BOOTSTRAP_USERNAME and HCM_BOOTSTRAP_PASSWORD to create the initial administrator");
            }
            if (password.length() < 12 || password.length() > 72) {
                throw new IllegalStateException("HCM_BOOTSTRAP_PASSWORD must contain between 12 and 72 characters");
            }
            HcmUser bootstrapUser = users.findByUsernameIgnoreCase(username)
                    .orElseGet(() -> new HcmUser(username, passwordEncoder.encode(password), HcmRole.ADMIN));
            if (bootstrapUser.getRole() != HcmRole.ADMIN) {
                bootstrapUser.setRole(HcmRole.ADMIN);
            }
            users.save(bootstrapUser);
        };
    }
}
