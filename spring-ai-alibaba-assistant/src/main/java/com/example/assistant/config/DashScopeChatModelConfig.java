package com.example.assistant.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DashScopeChatModelConfig {

	@Bean
	public ChatModel chatModel(@Value("${spring.ai.dashscope.api-key}") String apiKey) {
		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalStateException(
				"Missing DashScope API key. Please set environment variable AI_DASHSCOPE_API_KEY (or spring.ai.dashscope.api-key).");
		}

		DashScopeApi dashScopeApi = DashScopeApi.builder()
			.apiKey(apiKey)
			.build();

		return DashScopeChatModel.builder()
			.dashScopeApi(dashScopeApi)
			.build();
	}
}
