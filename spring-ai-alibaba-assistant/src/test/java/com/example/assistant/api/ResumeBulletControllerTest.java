package com.example.assistant.api;

import com.example.assistant.model.resume.ResumeBulletResponse;
import com.example.assistant.service.resume.ResumeBulletService;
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

@WebMvcTest(ResumeBulletController.class)
class ResumeBulletControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ResumeBulletService resumeBulletService;

	@Test
	void shouldRejectInvalidPayloadWhenReadmeTooShort() throws Exception {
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

		mockMvc.perform(post("/api/resume/project-bullets")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error").exists());
	}

	@Test
	void shouldAllowEmptyFollowupAnswers() throws Exception {
		String body = """
			{
			  "targetRole": "FRONTEND",
			  "readmeText": "# Study Planner\\nA planner app for students with task views, reminders, and dashboards for course work.",
			  "answers": {
			    "ownership": "",
			    "problem": "",
			    "decisions": "",
			    "outcomes": "",
			    "extras": ""
			  }
			}
			""";

		given(resumeBulletService.generate(any()))
			.willReturn(new ResumeBulletResponse(List.of("Built dashboard", "Improved performance")));

		mockMvc.perform(post("/api/resume/project-bullets")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.bullets[0]").value("Built dashboard"))
			.andExpect(jsonPath("$.bullets[1]").value("Improved performance"));
	}

	@Test
	void shouldReturnBulletsForValidPayload() throws Exception {
		String body = """
			{
			  "targetRole": "FRONTEND",
			  "readmeText": "# Study Planner\\nA planner app for students with task views and reminders.",
			  "answers": {
			    "ownership": "Built dashboard, task form, and chart components",
			    "problem": "Students needed one place to track assignments",
			    "decisions": "Used reusable UI components and optimistic updates",
			    "outcomes": "Delivered a working demo and completed the MVP",
			    "extras": ""
			  }
			}
			""";

		given(resumeBulletService.generate(any()))
			.willReturn(new ResumeBulletResponse(List.of("Built dashboard", "Improved performance")));

		mockMvc.perform(post("/api/resume/project-bullets")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.bullets[0]").value("Built dashboard"))
			.andExpect(jsonPath("$.bullets[1]").value("Improved performance"));
	}

	@Test
	void shouldReturnServerErrorWhenGenerationFails() throws Exception {
		String body = """
			{
			  "targetRole": "AI_APPLICATION",
			  "readmeText": "# Tutor Bot\\nAn AI tutor app for mock interviews and study planning.",
			  "answers": {
			    "ownership": "Integrated prompt flows and evaluation logic",
			    "problem": "Students needed guided interview practice",
			    "decisions": "Added structured prompting and output constraints",
			    "outcomes": "Built a working prototype for internal testing",
			    "extras": ""
			  }
			}
			""";

		given(resumeBulletService.generate(any()))
			.willThrow(new RuntimeException("boom"));

		mockMvc.perform(post("/api/resume/project-bullets")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
			.andExpect(status().is5xxServerError())
			.andExpect(jsonPath("$.error").value("生成项目描述失败，请稍后重试。"));
	}
}
