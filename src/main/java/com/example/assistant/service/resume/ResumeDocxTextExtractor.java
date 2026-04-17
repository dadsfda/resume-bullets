package com.example.assistant.service.resume;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Component
public class ResumeDocxTextExtractor {

	public String extract(byte[] bytes) throws IOException {
		try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(bytes))) {
			return document.getParagraphs().stream()
				.map(paragraph -> paragraph.getText() == null ? "" : paragraph.getText().trim())
				.filter(text -> !text.isBlank())
				.reduce((left, right) -> left + System.lineSeparator() + right)
				.orElse("");
		}
	}
}
