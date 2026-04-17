package com.example.assistant.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.assistant.memory.RedisChatMemoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class ChatMemoryConfigTest {

	@Test
	void createsChatMemoryBean() {
		ChatMemoryConfig config = new ChatMemoryConfig();
		StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
		ObjectMapper objectMapper = new ObjectMapper();
		RedisChatMemoryRepository repository = config.redisChatMemoryRepository(redisTemplate, objectMapper);

		ChatMemory chatMemory = config.chatMemory(repository);

		assertNotNull(chatMemory);
	}

	@Test
	void createsMessageChatMemoryAdvisorBean() {
		ChatMemoryConfig config = new ChatMemoryConfig();
		StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
		ObjectMapper objectMapper = new ObjectMapper();
		RedisChatMemoryRepository repository = config.redisChatMemoryRepository(redisTemplate, objectMapper);
		ChatMemory chatMemory = config.chatMemory(repository);

		MessageChatMemoryAdvisor advisor = config.messageChatMemoryAdvisor(chatMemory);

		assertNotNull(advisor);
	}
}
