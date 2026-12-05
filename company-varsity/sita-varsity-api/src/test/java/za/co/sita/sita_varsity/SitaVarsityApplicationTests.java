package za.co.sita.sita_varsity;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:varsity-test;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"app.security.username=test-service",
		"app.security.password=test-only-password-long-enough"
})
class SitaVarsityApplicationTests {

	@Test
	void contextLoads() {
	}

}
