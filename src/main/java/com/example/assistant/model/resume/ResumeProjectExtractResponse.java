package com.example.assistant.model.resume;

public record ResumeProjectExtractResponse(
	String projectText,
	String sourceType,
	boolean hasProjects,
	String message
) {
}
