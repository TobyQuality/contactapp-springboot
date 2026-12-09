package com.example.contactapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"jwt.secret=test-only-secret-that-is-long-enough-for-hs256",
		"spring.datasource.url=jdbc:h2:mem:contactapp-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
		"spring.datasource.username=sa",
		"spring.datasource.password="
})
class ContactappApplicationTests {

	@Test
	void contextLoads() {
	}

}
