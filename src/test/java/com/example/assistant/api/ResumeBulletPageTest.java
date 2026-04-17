package com.example.assistant.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ResumeBulletPageTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldServeResumeBulletPage() throws Exception {
		mockMvc.perform(get("/resume-bullets.html"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("resume-bullets.css")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"workspace\"")));
	}

	@Test
	void shouldServeResumeBulletScript() throws Exception {
		mockMvc.perform(get("/resume-bullets.js"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("requestBullets")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("generateButton")));
	}

	@Test
	void shouldServeInterviewSimulatorEntry() throws Exception {
		mockMvc.perform(get("/resume-bullets.html"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"generateInterviewButton\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"interview-panel\"")));
	}

	@Test
	void shouldServeInterviewFollowUpContainer() throws Exception {
		mockMvc.perform(get("/resume-bullets.html"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"interviewFollowUpPanel\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"interviewFollowUpList\"")));
	}

	@Test
	void shouldServeResumeModeEntry() throws Exception {
		mockMvc.perform(get("/resume-bullets.html"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"inputModeTabs\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"resumeModePanel\"")));
	}

	@Test
	void shouldServeResumeExtractionScriptHooks() throws Exception {
		mockMvc.perform(get("/resume-bullets.js"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("requestExtractProjects")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("extractProjectsButton")));
	}

	@Test
	void shouldNotReadDocxFileAsPlainTextInResumeMode() throws Exception {
		mockMvc.perform(get("/resume-bullets.js"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("resumeFileInput.addEventListener")))
			.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(
				"readUploadedFile(file, elements.resumeText"))));
	}

	@Test
	void shouldServeApplyExtractedProjectsButton() throws Exception {
		mockMvc.perform(get("/resume-bullets.html"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"applyExtractedProjectsButton\"")));
	}

	@Test
	void shouldServeHiddenRuleForModePanels() throws Exception {
		mockMvc.perform(get("/resume-bullets.css"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("[hidden]")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("display: none")));
	}

	@Test
	void shouldDisableCacheForResumeBulletStaticAssets() throws Exception {
		mockMvc.perform(get("/resume-bullets.js"))
			.andExpect(status().isOk())
			.andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")));

		mockMvc.perform(get("/resume-bullets.html"))
			.andExpect(status().isOk())
			.andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")));
	}
}
