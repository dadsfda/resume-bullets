package com.example.assistant.tools;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfGenerateToolsTest {

	@Test
	void generatePdfCreatesPdfFileFromMarkdown() throws IOException {
		Path tempDirectory = Files.createTempDirectory("pdf-tools-test");
		PdfGenerateTools tools = new PdfGenerateTools(tempDirectory, (html, outputPath) -> {
			Files.writeString(outputPath, html);
			return outputPath;
		});

		String result = tools.generatePdf("# Hello\n\nThis is a pdf test.", "hello-test", true);

		assertTrue(result.contains(".pdf"));
		assertTrue(result.contains("hello-test"));
		Path outputPath = Path.of(result.substring(result.indexOf(':') + 1).trim());
		assertTrue(Files.exists(outputPath));
		String written = Files.readString(outputPath);
		assertTrue(written.contains("<h1>Hello</h1>"));
		assertTrue(written.contains("<p>This is a pdf test.</p>"));
	}

	@Test
	void generatePdfRejectsBlankContent() {
		PdfGenerateTools tools = new PdfGenerateTools(Path.of("generated/pdfs"), (html, outputPath) -> outputPath);

		assertThrows(IllegalArgumentException.class, () -> tools.generatePdf("   ", "demo", false));
	}

	@Test
	void findAvailableFontsReturnsExistingPathsOnly() throws IOException {
		Path existingFont = Files.createTempFile("font", ".ttf");
		Path missingFont = existingFont.resolveSibling("missing-font.ttf");

		List<Path> availableFonts = PdfGenerateTools.findAvailableFonts(List.of(missingFont, existingFont));

		assertEquals(List.of(existingFont), availableFonts);
	}

	@Test
	void generatePdfUsesFirstTenCharactersWhenFileNameMissing() throws IOException {
		Path tempDirectory = Files.createTempDirectory("pdf-tools-name-test");
		PdfGenerateTools tools = new PdfGenerateTools(tempDirectory, (html, outputPath) -> {
			Files.writeString(outputPath, html);
			return outputPath;
		});

		String result = tools.generatePdf("鱼皮编程导航网站介绍内容更多一些", null, false);

		Path outputPath = Path.of(result.substring(result.indexOf(':') + 1).trim());
		assertTrue(outputPath.getFileName().toString().startsWith("鱼皮编程导航网站介绍"));
		assertTrue(outputPath.getFileName().toString().endsWith(".pdf"));
	}
}
