package com.transturkish.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:contexto_test;DB_CLOSE_DELAY=-1")
class TransturkishBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
