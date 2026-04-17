package com.example.assistant.api;

import com.example.assistant.model.resume.ResumeProjectExtractResponse;
import com.example.assistant.service.resume.ResumeDocxTextExtractor;
import com.example.assistant.service.resume.ResumeProjectExtractService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resume")
public class ResumeProjectExtractController {

	private final ResumeProjectExtractService resumeProjectExtractService;
	private final ResumeDocxTextExtractor resumeDocxTextExtractor;

	public ResumeProjectExtractController(ResumeProjectExtractService resumeProjectExtractService,
			ResumeDocxTextExtractor resumeDocxTextExtractor) {
		this.resumeProjectExtractService = resumeProjectExtractService;
		this.resumeDocxTextExtractor = resumeDocxTextExtractor;
	}

	@PostMapping(path = "/extract-projects", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResumeProjectExtractResponse extract(@RequestParam(required = false) MultipartFile resumeFile,
			@RequestParam(required = false) String resumeText) throws Exception {
		boolean noFile = resumeFile == null || resumeFile.isEmpty();
		String normalizedText = resumeText == null ? "" : resumeText.trim();
		if (noFile && normalizedText.isBlank()) {
			throw new ResumeProjectExtractException("请上传简历文件或粘贴简历文本。");
		}

		String sourceType = "TEXT";
		if (!noFile) {
			normalizedText = resumeDocxTextExtractor.extract(resumeFile.getBytes());
			sourceType = "DOCX";
		}

		ResumeProjectExtractResponse extracted = resumeProjectExtractService.extract(normalizedText);
		return new ResumeProjectExtractResponse(
			extracted.projectText(),
			sourceType,
			extracted.hasProjects(),
			extracted.message()
		);
	}
}
