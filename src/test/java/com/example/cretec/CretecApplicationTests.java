package com.example.cretec;

import com.example.cretec.event.OrderCreatedEvent;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;

@SpringBootTest
class CretecApplicationTests {

	@Test
	void contextLoads() {
	}

	@TestConfiguration
	static class TestKafkaConfig {

		@Bean
		KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate() {
			return Mockito.mock(KafkaTemplate.class);
		}
	}
}
