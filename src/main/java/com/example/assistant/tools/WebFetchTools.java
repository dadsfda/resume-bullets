package com.example.assistant.tools;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;

@Component
public class WebFetchTools {

	private final HtmlFetcher htmlFetcher;

	@Autowired
	public WebFetchTools() {
		this(url -> Jsoup.connect(url)
			.userAgent("Mozilla/5.0")
			.timeout(10000)
			.execute()
			.body());
	}

	WebFetchTools(HtmlFetcher htmlFetcher) {
		this.htmlFetcher = htmlFetcher;
	}

	@Tool(description = "Fetch a web page by URL and return the page title, canonical URL, and readable text content.")
	public String fetchWebPage(String url) {
		if (url == null || url.isBlank()) {
			throw new IllegalArgumentException("URL must not be blank");
		}

		String normalizedUrl = url.trim();
		validateUrl(normalizedUrl);

		try {
			String html = htmlFetcher.fetch(normalizedUrl);
			Document document = Jsoup.parse(html, normalizedUrl);
			document.select("script, style, noscript, iframe, svg").remove();

			String title = document.title();
			String canonicalUrl = extractCanonicalUrl(document, normalizedUrl);
			String content = extractReadableContent(document);

			StringBuilder builder = new StringBuilder();
			builder.append("Title: ").append(title.isBlank() ? "Untitled" : title).append('\n');
			builder.append("URL: ").append(canonicalUrl).append('\n');
			builder.append("Content:").append('\n');
			builder.append(content.isBlank() ? "No readable content found." : content);
			return builder.toString();
		}
		catch (IOException e) {
			throw new IllegalStateException("Failed to fetch web page: " + e.getMessage(), e);
		}
	}

	private void validateUrl(String url) {
		URI uri = URI.create(url);
		String scheme = uri.getScheme();
		if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
			throw new IllegalArgumentException("Only http and https URLs are supported");
		}
	}

	private String extractCanonicalUrl(Document document, String fallbackUrl) {
		Element canonical = document.selectFirst("link[rel=canonical]");
		if (canonical == null) {
			return fallbackUrl;
		}

		String href = canonical.absUrl("href");
		return href.isBlank() ? fallbackUrl : href;
	}

	private String extractReadableContent(Document document) {
		Element root = firstNonNull(
			document.selectFirst("main"),
			document.selectFirst("article"),
			document.body()
		);
		if (root == null) {
			return "";
		}

		String text = root.text().replaceAll("\\s+", " ").trim();
		if (text.length() <= 4000) {
			return text;
		}
		return text.substring(0, 4000) + "...";
	}

	private Element firstNonNull(Element... elements) {
		for (Element element : elements) {
			if (element != null) {
				return element;
			}
		}
		return null;
	}

	@FunctionalInterface
	interface HtmlFetcher {

		String fetch(String url) throws IOException;
	}
}
