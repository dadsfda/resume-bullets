package com.example.assistant.service.interview;

import com.example.assistant.advisor.MyLoggerAdvisor;
import com.example.assistant.model.interview.ProjectInterviewFollowUpRequest;
import com.example.assistant.model.interview.ProjectInterviewFollowUpResponse;
import com.example.assistant.model.resume.FollowupAnswers;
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

class ProjectInterviewFollowUpServiceTest {

	@Test
	void shouldParseFollowUpResponse() {
		ChatModel chatModel = mock(ChatModel.class);
		when(chatModel.call(any(Prompt.class))).thenReturn(
			new ChatResponse(List.of(new Generation(new AssistantMessage("""
				F1: 如果权限模型继续扩展，你会怎么重构？
				Intent: 考察可扩展性思维
				Guide: 说明角色拆分、资源维度与维护成本
				F2: 如果要做多端登录控制，你会怎么设计？
				Intent: 考察鉴权扩展能力
				Guide: 说明 token 管理、状态同步与安全考虑
				"""))))
		);

		ProjectInterviewFollowUpServiceImpl service = new ProjectInterviewFollowUpServiceImpl(
			chatModel,
			new MyLoggerAdvisor(),
			new ProjectInterviewPromptBuilder(),
			new ResumeRagContextService()
		);

		ProjectInterviewFollowUpResponse response = service.generate(new ProjectInterviewFollowUpRequest(
			TargetRole.BACKEND,
			"# Campus API\nA backend service for student workflows.",
			new FollowupAnswers("", "", "", "", ""),
			"你为什么这样设计接口鉴权？"
		));

		assertEquals("你为什么这样设计接口鉴权？", response.question());
		assertEquals(2, response.followUps().size());
		assertEquals("如果权限模型继续扩展，你会怎么重构？", response.followUps().get(0).question());
	}
}
