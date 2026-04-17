package com.example.assistant.api;

import com.example.assistant.model.interview.InterviewFollowUpItem;
import com.example.assistant.model.interview.InterviewQuestionItem;
import com.example.assistant.model.interview.ProjectInterviewFollowUpResponse;
import com.example.assistant.model.interview.ProjectInterviewQuestionsResponse;
import com.example.assistant.service.interview.ProjectInterviewFollowUpService;
import com.example.assistant.service.interview.ProjectInterviewQuestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectInterviewController.class)
class ProjectInterviewControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ProjectInterviewQuestionService projectInterviewQuestionService;

	@MockBean
	private ProjectInterviewFollowUpService projectInterviewFollowUpService;

	@Test
	void shouldRejectQuestionBankRequestWhenReadmeTooShort() throws Exception {
		String body = """
			{
			  "targetRole": "FRONTEND",
			  "readmeText": "short",
			  "answers": {
			    "ownership": "",
			    "problem": "",
			    "decisions": "",
			    "outcomes": "",
			    "extras": ""
			  }
			}
			""";

		mockMvc.perform(post("/api/interview/project-questions")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isBadRequest());
	}

	@Test
	void shouldReturnQuestionBankForValidPayload() throws Exception {
		String body = """
			{
			  "targetRole": "BACKEND",
			  "readmeText": "# Campus API\\nA backend service for student workflows.",
			  "answers": {
			    "ownership": "",
			    "problem": "",
			    "decisions": "",
			    "outcomes": "",
			    "extras": ""
			  }
			}
			""";

		given(projectInterviewQuestionService.generate(any()))
			.willReturn(new ProjectInterviewQuestionsResponse(List.of(
				new InterviewQuestionItem("q1", "你为什么这样设计接口鉴权？", "考察鉴权模型与安全边界", "说明方案选择、适用场景与权衡")
			)));

		mockMvc.perform(post("/api/interview/project-questions")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.questions[0].id").value("q1"))
			.andExpect(jsonPath("$.questions[0].question").value("你为什么这样设计接口鉴权？"));
	}

	@Test
	void shouldRejectFollowUpRequestWhenSelectedQuestionIsBlank() throws Exception {
		String body = """
			{
			  "targetRole": "BACKEND",
			  "readmeText": "# Campus API\\nA backend service for student workflows.",
			  "answers": {
			    "ownership": "",
			    "problem": "",
			    "decisions": "",
			    "outcomes": "",
			    "extras": ""
			  },
			  "selectedQuestion": ""
			}
			""";

		mockMvc.perform(post("/api/interview/project-questions/follow-up")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isBadRequest());
	}

	@Test
	void shouldReturnFollowUpsForValidPayload() throws Exception {
		String body = """
			{
			  "targetRole": "BACKEND",
			  "readmeText": "# Campus API\\nA backend service for student workflows.",
			  "answers": {
			    "ownership": "",
			    "problem": "",
			    "decisions": "",
			    "outcomes": "",
			    "extras": ""
			  },
			  "selectedQuestion": "你为什么这样设计接口鉴权？"
			}
			""";

		given(projectInterviewFollowUpService.generate(any()))
			.willReturn(new ProjectInterviewFollowUpResponse(
				"你为什么这样设计接口鉴权？",
				List.of(new InterviewFollowUpItem("如果权限模型继续扩展，你会怎么重构？", "考察可扩展性思维", "说明角色拆分、资源维度与维护成本"))
			));

		mockMvc.perform(post("/api/interview/project-questions/follow-up")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.question").value("你为什么这样设计接口鉴权？"))
			.andExpect(jsonPath("$.followUps[0].question").value("如果权限模型继续扩展，你会怎么重构？"));
	}

	@Test
	void shouldReturnServerErrorWhenQuestionGenerationFails() throws Exception {
		String body = """
			{
			  "targetRole": "BACKEND",
			  "readmeText": "# Campus API\\nA backend service for student workflows.",
			  "answers": {
			    "ownership": "",
			    "problem": "",
			    "decisions": "",
			    "outcomes": "",
			    "extras": ""
			  }
			}
			""";

		given(projectInterviewQuestionService.generate(any()))
			.willThrow(new RuntimeException("boom"));

		mockMvc.perform(post("/api/interview/project-questions")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().is5xxServerError())
			.andExpect(jsonPath("$.error").exists());
	}
}
