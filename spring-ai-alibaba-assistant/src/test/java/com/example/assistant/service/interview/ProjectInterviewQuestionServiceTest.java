package com.example.assistant.service.interview;

import com.example.assistant.advisor.MyLoggerAdvisor;
import com.example.assistant.model.interview.ProjectInterviewQuestionsResponse;
import com.example.assistant.model.resume.FollowupAnswers;
import com.example.assistant.model.resume.ResumeBulletRequest;
import com.example.assistant.model.resume.TargetRole;
import com.example.assistant.service.resume.ResumeRagContextService;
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

class ProjectInterviewQuestionServiceTest {

	@Test
	void shouldParseQuestionBankResponse() {
		ChatModel chatModel = mock(ChatModel.class);
		when(chatModel.call(any(Prompt.class))).thenReturn(
			new ChatResponse(List.of(new Generation(new AssistantMessage("""
				Q1: 你为什么这样设计接口鉴权？
				Intent: 考察鉴权模型与安全边界
				Guide: 说明方案选择、适用场景与权衡
				Q2: 你为什么使用缓存？
				Intent: 考察性能优化思路
				Guide: 说明命中策略、收益与一致性处理
				"""))))
		);

		ProjectInterviewQuestionServiceImpl service = new ProjectInterviewQuestionServiceImpl(
			chatModel,
			new MyLoggerAdvisor(),
			new ProjectInterviewPromptBuilder(),
			new ResumeRagContextService()
		);

		ProjectInterviewQuestionsResponse response = service.generate(new ResumeBulletRequest(
			TargetRole.BACKEND,
			"# Campus API\nA backend service for student workflows.",
			new FollowupAnswers("", "", "", "", "")
		));

		assertEquals(2, response.questions().size());
		assertEquals("q1", response.questions().get(0).id());
		assertEquals("你为什么这样设计接口鉴权？", response.questions().get(0).question());
	}
}
