package com.example.assistant.memory;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RedisChatMemoryRepositoryTest {

	@Test
	void savesMessagesAsJsonAndTracksConversationId() {
		StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
		ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
		SetOperations<String, String> setOperations = mock(SetOperations.class);
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(redisTemplate.opsForSet()).thenReturn(setOperations);
		RedisChatMemoryRepository repository = new RedisChatMemoryRepository(redisTemplate, new ObjectMapper());

		List<Message> messages = List.of(new UserMessage("hello"), new AssistantMessage("hello there"));

		repository.saveAll("user-1", messages);

		verify(valueOperations).set(anyString(), anyString());
		verify(setOperations).add(RedisChatMemoryRepository.CONVERSATION_IDS_KEY, "user-1");
	}

	@Test
	void restoresMessagesFromRedisJson() {
		StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
		ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
		SetOperations<String, String> setOperations = mock(SetOperations.class);
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(redisTemplate.opsForSet()).thenReturn(setOperations);
		RedisChatMemoryRepository repository = new RedisChatMemoryRepository(redisTemplate, new ObjectMapper());
		List<Message> original = List.of(
			SystemMessage.builder().text("system prompt").build(),
			UserMessage.builder().text("search for it").build(),
			AssistantMessage.builder()
				.content("let me search first")
				.toolCalls(List.of(new AssistantMessage.ToolCall("call-1", "function", "searchWeb", "{\"q\":\"yupi\"}")))
				.build(),
			ToolResponseMessage.builder()
				.responses(List.of(new ToolResponseMessage.ToolResponse("call-1", "searchWeb", "search result")))
				.build()
		);

		String storedJson = repository.serializeMessages(original);
		when(valueOperations.get("chat:memory:user-2")).thenReturn(storedJson);

		List<Message> restored = repository.findByConversationId("user-2");

		assertEquals(4, restored.size());
		assertEquals("system prompt", restored.get(0).getText());
		assertEquals("search for it", restored.get(1).getText());
		assertEquals("let me search first", restored.get(2).getText());
		assertTrue(restored.get(2) instanceof AssistantMessage);
		assertEquals(1, ((AssistantMessage) restored.get(2)).getToolCalls().size());
		assertTrue(restored.get(3) instanceof ToolResponseMessage);
		assertEquals(1, ((ToolResponseMessage) restored.get(3)).getResponses().size());
	}

	@Test
	void returnsTrackedConversationIds() {
		StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
		ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
		SetOperations<String, String> setOperations = mock(SetOperations.class);
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(redisTemplate.opsForSet()).thenReturn(setOperations);
		when(setOperations.members(RedisChatMemoryRepository.CONVERSATION_IDS_KEY)).thenReturn(Set.of("user-1", "user-2"));
		RedisChatMemoryRepository repository = new RedisChatMemoryRepository(redisTemplate, new ObjectMapper());

		List<String> conversationIds = repository.findConversationIds();

		assertEquals(2, conversationIds.size());
		assertTrue(conversationIds.contains("user-1"));
		assertTrue(conversationIds.contains("user-2"));
	}

	@Test
	void deletesConversationKeyAndTrackingId() {
		StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
		ValueOperations<String, String> valueOperations = mock(ValueOperations.class);
		SetOperations<String, String> setOperations = mock(SetOperations.class);
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);
		when(redisTemplate.opsForSet()).thenReturn(setOperations);
		RedisChatMemoryRepository repository = new RedisChatMemoryRepository(redisTemplate, new ObjectMapper());

		repository.deleteByConversationId("user-3");

		verify(redisTemplate).delete("chat:memory:user-3");
		verify(setOperations).remove(RedisChatMemoryRepository.CONVERSATION_IDS_KEY, "user-3");
	}
}
