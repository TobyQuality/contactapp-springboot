package com.example.contactapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "jwt.secret=test-only-secret-that-is-long-enough-for-hs256")
class ContactappApplicationTests {

	@Test
	void contextLoads() {
	}

}
