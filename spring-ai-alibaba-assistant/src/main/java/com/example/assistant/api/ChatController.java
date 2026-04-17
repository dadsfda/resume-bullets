package com.example.assistant.api;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.example.assistant.advisor.MyLoggerAdvisor;
import com.example.assistant.tools.AssistantToolRegistry;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatController {

	private final ChatModel chatModel;
	private final AssistantToolRegistry toolRegistry;
	private final MyLoggerAdvisor myLoggerAdvisor;
	private final MessageChatMemoryAdvisor messageChatMemoryAdvisor;
	private final SyncMcpToolCallbackProvider mcpToolCallbackProvider;

	@Value("classpath:system-prompt/prompt.txt")
	private Resource systemPromptResource;

	private String systemPrompt;

	public ChatController(ChatModel chatModel, AssistantToolRegistry toolRegistry, MyLoggerAdvisor myLoggerAdvisor,
			MessageChatMemoryAdvisor messageChatMemoryAdvisor, SyncMcpToolCallbackProvider mcpToolCallbackProvider) {
		this.chatModel = chatModel;
		this.toolRegistry = toolRegistry;
		this.myLoggerAdvisor = myLoggerAdvisor;
		this.messageChatMemoryAdvisor = messageChatMemoryAdvisor;
		this.mcpToolCallbackProvider = mcpToolCallbackProvider;
	}

	private String getSystemPrompt() {
		if (this.systemPrompt == null) {
			try {
				this.systemPrompt = new String(
					systemPromptResource.getInputStream().readAllBytes(),
					StandardCharsets.UTF_8
				);
			}
			catch (IOException e) {
				throw new RuntimeException("Unable to load system prompt file", e);
			}
		}
		return this.systemPrompt;
	}

	public record ChatRequest(String message) {}

	public record ChatResponse(String generation) {}

	public record ToolDemoResponse(String message, String response) {}

	public record SearchToolDemoResponse(String query, String response) {}

	public record FetchToolDemoResponse(String url, String response) {}

	public record PdfToolDemoResponse(String content, String response) {}

	@PostMapping("/chat")
	public ChatResponse chat(@RequestBody ChatRequest request) throws GraphRunnerException {
		validateRequest(request);
		ReactAgent agent = ReactAgent.builder()
			.saver(new MemorySaver())
			.build();
		RunnableConfig config = RunnableConfig.builder()
			.threadId("1")
			.build();
		AssistantMessage message = agent.call("你好", config);
		return new ChatResponse(message.toString());
	}

	@GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Flux<String> streamChat(@RequestParam String message) {
		if (message == null || message.isBlank()) {
			return Flux.just("错误：消息不能为空");
		}

		return chatModel.stream(new Prompt(List.of(
			new SystemMessage(getSystemPrompt()),
			new UserMessage(message)
		))).map(chunk -> {
			var text = chunk.getResult().getOutput().getText();
			return text != null ? text : "";
		}).filter(text -> !text.isEmpty());
	}

	@GetMapping("/tool-demo")
	public ToolDemoResponse toolDemo(@RequestParam(defaultValue = "default") String conversationId,
			@RequestParam(defaultValue = "你知道鱼皮编程导航吗?帮我生成网站介绍的PDF?") String message) {
		String response = ChatClient.create(chatModel)
			.prompt(message)
			.advisors(advisorSpec -> advisorSpec
				.advisors(messageChatMemoryAdvisor, myLoggerAdvisor)
				.param("chat_memory_conversation_id", conversationId))
			.toolCallbacks(toolRegistry.getToolCallbacks())
			.toolCallbacks(mcpToolCallbackProvider)
			.call()
			.content();
		return new ToolDemoResponse(message, response);
	}

	private void validateRequest(ChatRequest request) {
		if (request == null || request.message() == null || request.message().isBlank()) {
			throw new IllegalArgumentException("消息不能为空");
		}
	}
}
