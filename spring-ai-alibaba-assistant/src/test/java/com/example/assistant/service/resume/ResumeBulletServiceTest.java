package com.example.assistant.service.resume;

import com.example.assistant.advisor.MyLoggerAdvisor;
import com.example.assistant.model.resume.FollowupAnswers;
import com.example.assistant.model.resume.ResumeBulletRequest;
import com.example.assistant.model.resume.ResumeBulletResponse;
import com.example.assistant.model.resume.TargetRole;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ResumeBulletServiceTest {

	@Test
	void shouldParseBulletsFromModelResponse() {
		ChatModel chatModel = mock(ChatModel.class);
		MyLoggerAdvisor myLoggerAdvisor = new MyLoggerAdvisor();
		ResumePromptBuilder promptBuilder = new ResumePromptBuilder();
		ResumeRagContextService ragContextService = new ResumeRagContextService();

		when(chatModel.call(any(Prompt.class))).thenReturn(
			new ChatResponse(List.of(new Generation(new AssistantMessage("- Built dashboard\n- Improved performance"))))
		);

		ResumeBulletService service = new ResumeBulletService(
			chatModel,
			myLoggerAdvisor,
			promptBuilder,
			ragContextService
		);

		ResumeBulletResponse response = service.generate(new ResumeBulletRequest(
			TargetRole.FRONTEND,
			"# Study Planner\nA planner app for students with dashboards and reminders.",
			new FollowupAnswers(
				"Built dashboard and task form",
				"Students needed one place to manage assignments",
				"Used reusable UI components and optimistic updates",
				"Delivered a working MVP",
				""
			)
		));

		assertEquals(List.of("Built dashboard", "Improved performance"), response.bullets());
	}
}
