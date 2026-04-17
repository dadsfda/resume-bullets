package com.example.assistant.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice(assignableTypes = ResumeProjectExtractController.class)
public class ResumeProjectExtractExceptionHandler {

	@ExceptionHandler(ResumeProjectExtractException.class)
	public ResponseEntity<Map<String, String>> handleIllegalArgument(ResumeProjectExtractException exception) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
			.body(Map.of("error", exception.getMessage()));
	}
}
