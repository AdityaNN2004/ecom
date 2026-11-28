package com.ecom;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Needs a reachable database (see application-test.properties / DB_URL) - run it as an integration test.
@SpringBootTest(properties = "app.jwt.secret=test-secret-test-secret-test-secret-0123456789")
class EcomApplicationTests {

	@Test
	void contextLoads() {
	}
}
