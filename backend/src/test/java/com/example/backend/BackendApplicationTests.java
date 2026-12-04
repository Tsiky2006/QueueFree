package com.example.backend;

import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class BackendApplicationTests {
	@MockitoBean
	FirebaseApp firebaseApp;

	@MockitoBean
	Firestore firestore;

	@Test
	void contextLoads() {
	}

}
