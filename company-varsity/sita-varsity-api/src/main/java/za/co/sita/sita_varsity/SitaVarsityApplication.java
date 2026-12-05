package za.co.sita.sita_varsity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;
import za.co.sita.sita_varsity.course.Course;
import za.co.sita.sita_varsity.course.CourseRepository;

@SpringBootApplication
public class SitaVarsityApplication {
	@Bean
	@Profile("!prod")
	CommandLineRunner seedCourses(CourseRepository courses) {
		return args -> {
			seed(courses, "SV-ORI-001", "SITA Varsity Orientation", "Onboarding", "Introduction to SITA, its services, values and workplace practices.", 2, true);
			seed(courses, "CYBER-001", "Cyber Security Awareness", "Cyber Security", "Core cyber security awareness for all employees.", 3, true);
			seed(courses, "POPIA-001", "Information Privacy Essentials", "Compliance", "Practical handling of personal information and privacy responsibilities.", 2, true);
			seed(courses, "LEAD-001", "Foundations of Leadership", "Professional Development", "Optional introduction to team leadership and coaching.", 5, false);
		};
	}

	private static void seed(CourseRepository courses, String code, String title, String category,
			String description, int durationHours, boolean mandatory) {
		if (!courses.existsByCodeIgnoreCase(code)) {
			courses.save(Course.builder().code(code).title(title).category(category).description(description)
					.durationHours(durationHours).status("ACTIVE").mandatory(mandatory).build());
		}
	}
	@Bean
	PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

	@Bean
	UserDetailsService userDetailsService(@Value("${app.security.username:}") String username,
			@Value("${app.security.password:}") String password, PasswordEncoder encoder) {
		if (username.isBlank() || password.length() < 16)
			throw new IllegalStateException("Configure VARSITY_API_USERNAME and VARSITY_API_PASSWORD (at least 16 characters)");
		return new InMemoryUserDetailsManager(User.withUsername(username).password(encoder.encode(password)).roles("SERVICE").build());
	}
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http,
			@Value("${app.security.swagger-enabled:false}") boolean swaggerEnabled) throws Exception {
		return http.csrf(c -> c.disable())
				.cors(Customizer.withDefaults())
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.httpBasic(Customizer.withDefaults())
				.authorizeHttpRequests(a -> a
						.requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
						.requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").access((auth, context) ->
								new org.springframework.security.authorization.AuthorizationDecision(swaggerEnabled))
						.anyRequest().authenticated())
				.build();
	}

	@Bean
	CorsConfigurationSource corsConfigurationSource(
			@Value("${app.security.cors.allowed-origins:http://localhost:4200}") List<String> allowedOrigins) {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(allowedOrigins);
		configuration.setAllowedMethods(List.of("GET", "POST", "PATCH", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("Accept", "Authorization", "Content-Type", "Idempotency-Key"));
		configuration.setAllowCredentials(false);
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/api/**", configuration);
		return source;
	}

	public static void main(String[] args) {
		SpringApplication.run(SitaVarsityApplication.class, args);
	}

}
