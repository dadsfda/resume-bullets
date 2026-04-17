package com.example.assistant.api;

import com.example.assistant.model.resume.ResumeProjectExtractResponse;
import com.example.assistant.service.resume.ResumeDocxTextExtractor;
import com.example.assistant.service.resume.ResumeProjectExtractService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ResumeProjectExtractController.class)
class ResumeProjectExtractControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ResumeProjectExtractService resumeProjectExtractService;

	@MockBean
	private ResumeDocxTextExtractor resumeDocxTextExtractor;

	@Test
	void shouldRejectWhenResumeFileAndTextAreBothMissing() throws Exception {
		mockMvc.perform(multipart("/api/resume/extract-projects"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error").exists());
	}

	@Test
	void shouldExtractProjectsFromResumeText() throws Exception {
		given(resumeProjectExtractService.extract(any()))
			.willReturn(new ResumeProjectExtractResponse("项目经历\n校园二手交易平台", "TEXT", true, "已提取到项目经历，请确认后继续优化。"));

		mockMvc.perform(multipart("/api/resume/extract-projects")
				.param("resumeText", "项目经历\n校园二手交易平台"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.hasProjects").value(true))
			.andExpect(jsonPath("$.sourceType").value("TEXT"));
	}

	@Test
	void shouldExtractProjectsFromResumeFile() throws Exception {
		MockMultipartFile file = new MockMultipartFile(
			"resumeFile",
			"resume.docx",
			"application/vnd.openxmlformats-officedocument.wordprocessingml.document",
			"fake".getBytes()
		);

		given(resumeDocxTextExtractor.extract(any())).willReturn("项目经历\n校园二手交易平台");
		given(resumeProjectExtractService.extract(any()))
			.willReturn(new ResumeProjectExtractResponse("项目经历\n校园二手交易平台", "DOCX", true, "已提取到项目经历，请确认后继续优化。"));

		mockMvc.perform(multipart("/api/resume/extract-projects").file(file))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.hasProjects").value(true))
			.andExpect(jsonPath("$.sourceType").value("DOCX"));
	}
}
