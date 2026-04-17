package com.example.assistant.service.resume;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ResumeDocxTextExtractorTest {

	@Test
	void shouldExtractPlainTextFromDocx() throws Exception {
		byte[] bytes = Files.readAllBytes(Path.of("src/test/resources/resume/sample-resume.docx"));

		String text = new ResumeDocxTextExtractor().extract(bytes);

		assertTrue(text.contains("项目经历"));
		assertTrue(text.contains("校园二手交易平台"));
	}
}
