package com.example.assistant.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice(assignableTypes = ResumeBulletController.class)
public class ResumeBulletExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException exception) {
		String errorMessage = exception.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(this::formatFieldError)
			.distinct()
			.collect(Collectors.joining("；"));

		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
			.body(Map.of("error", errorMessage));
	}

	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException exception) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
			.body(Map.of("error", "生成项目描述失败，请稍后重试。"));
	}

	private String formatFieldError(FieldError error) {
		return switch (error.getField()) {
			case "readmeText" -> "README 或项目文档内容至少需要 30 个字符";
			case "answers.ownership" -> "你负责的内容最多不能超过 1000 个字符";
			case "answers.problem" -> "项目问题描述最多不能超过 1000 个字符";
			case "answers.decisions" -> "技术决策描述最多不能超过 1000 个字符";
			case "answers.outcomes" -> "项目结果描述最多不能超过 1000 个字符";
			case "answers.extras" -> "补充信息最多不能超过 1000 个字符";
			default -> error.getDefaultMessage() == null ? "请求参数不合法" : error.getDefaultMessage();
		};
	}
}
