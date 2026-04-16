package com.example.assistant.tools;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class PdfGenerateTools {

	private static final DateTimeFormatter FILE_NAME_TIME_FORMAT =
		DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
	private static final List<Path> DEFAULT_CJK_FONT_CANDIDATES = List.of(
		Paths.get("src", "main", "resources", "fonts", "NotoSansSC-Regular.ttf"),
		Paths.get("src", "main", "resources", "fonts", "NotoSansSC-VF.ttf"),
		Paths.get("C:", "Windows", "Fonts", "NotoSansSC-VF.ttf"),
		Paths.get("C:", "Windows", "Fonts", "NotoSerifSC-VF.ttf"),
		Paths.get("C:", "Windows", "Fonts", "simhei.ttf"),
		Paths.get("C:", "Windows", "Fonts", "simsunb.ttf"),
		Paths.get("C:", "Windows", "Fonts", "Deng.ttf")
	);
	private static final String PDF_BODY_FONT_STACK = "\"Noto Sans SC\", \"Microsoft YaHei\", SimHei, SimSun, serif";

	private final Path outputDirectory;
	private final PdfWriter pdfWriter;
	private final Parser markdownParser;
	private final HtmlRenderer htmlRenderer;

	@Autowired
	public PdfGenerateTools() {
		this(Paths.get("generated", "pdfs"), defaultPdfWriter());
	}

	PdfGenerateTools(Path outputDirectory, PdfWriter pdfWriter) {
		this.outputDirectory = outputDirectory;
		this.pdfWriter = pdfWriter;
		this.markdownParser = Parser.builder().build();
		this.htmlRenderer = HtmlRenderer.builder().build();
	}

	@Tool(description = "Generate a PDF file from text or Markdown content and return the saved file path.")
	public String generatePdf(String content, String fileName, Boolean markdown) {
		if (content == null || content.isBlank()) {
			throw new IllegalArgumentException("PDF content must not be blank");
		}

		try {
			Files.createDirectories(outputDirectory);
			Path outputPath = outputDirectory.resolve(resolveFileName(fileName, content.trim()));
			String html = buildHtmlDocument(content.trim(), Boolean.TRUE.equals(markdown));
			Path writtenPath = pdfWriter.write(html, outputPath);
			return "PDF generated: " + writtenPath.toAbsolutePath().normalize();
		}
		catch (IOException e) {
			throw new IllegalStateException("Failed to generate PDF: " + e.getMessage(), e);
		}
	}

	private String resolveFileName(String fileName, String content) {
		String timestamp = FILE_NAME_TIME_FORMAT.format(LocalDateTime.now());
		String baseName;
		if (fileName == null || fileName.isBlank()) {
			baseName = sanitizeFileName(extractLeadingText(content, 10));
		}
		else {
			baseName = sanitizeFileName(fileName.trim());
		}
		if (baseName.isBlank()) {
			baseName = "document";
		}
		return baseName + "-" + timestamp + ".pdf";
	}

	private String sanitizeFileName(String fileName) {
		return fileName
			.replaceAll("[\\\\/:*?\"<>|\\r\\n\\t]+", "-")
			.replaceAll("\\s+", "")
			.replaceAll("-{2,}", "-")
			.replaceAll("^-|-$", "");
	}

	private String extractLeadingText(String content, int maxChars) {
		String normalized = content.replaceAll("\\s+", "");
		if (normalized.length() <= maxChars) {
			return normalized;
		}
		return normalized.substring(0, maxChars);
	}

	private String buildHtmlDocument(String content, boolean markdown) {
		String body = markdown
			? htmlRenderer.render(markdownParser.parse(content))
			: "<p>" + escapeHtml(content).replace("\n", "<br />") + "</p>";

		return """
			<!DOCTYPE html>
			<html lang="zh-CN">
			<head>
			  <meta charset="UTF-8" />
			  <style>
			    body { font-family: %s; font-size: 12pt; line-height: 1.6; padding: 24px; }
			    h1, h2, h3 { margin-top: 1.2em; }
			    pre { background: #f5f5f5; padding: 12px; white-space: pre-wrap; }
			    code { font-family: Consolas, monospace; }
			  </style>
			</head>
			<body>
			%s
			</body>
			</html>
			""".formatted(PDF_BODY_FONT_STACK, body);
	}

	private String escapeHtml(String content) {
		return content
			.replace("&", "&amp;")
			.replace("<", "&lt;")
			.replace(">", "&gt;")
			.replace("\"", "&quot;");
	}

	private static PdfWriter defaultPdfWriter() {
		return (html, outputPath) -> {
			try (OutputStream outputStream = Files.newOutputStream(outputPath)) {
				PdfRendererBuilder builder = new PdfRendererBuilder();
				builder.useFastMode();
				registerCjkFonts(builder);
				builder.withHtmlContent(html, outputPath.getParent().toUri().toString());
				builder.toStream(outputStream);
				builder.run();
				return outputPath;
			}
			catch (Exception e) {
				throw new IOException("PDF rendering failed", e);
			}
		};
	}

	static List<Path> findAvailableFonts(List<Path> candidates) {
		return candidates.stream()
			.filter(Files::exists)
			.toList();
	}

	private static void registerCjkFonts(PdfRendererBuilder builder) {
		for (Path fontPath : findAvailableFonts(DEFAULT_CJK_FONT_CANDIDATES)) {
			try {
				String fontFamily = guessFontFamily(fontPath);
				builder.useFont(fontPath.toFile(), fontFamily);
			}
			catch (Exception ignored) {
				// Keep trying the next font candidate so PDF generation still works on different machines.
			}
		}
	}

	private static String guessFontFamily(Path fontPath) {
		String fileName = fontPath.getFileName().toString().toLowerCase();
		if (fileName.contains("noto")) {
			return "Noto Sans SC";
		}
		if (fileName.contains("deng")) {
			return "DengXian";
		}
		if (fileName.contains("hei")) {
			return "SimHei";
		}
		return "SimSun";
	}

	@FunctionalInterface
	interface PdfWriter {

		Path write(String html, Path outputPath) throws IOException;
	}
}
