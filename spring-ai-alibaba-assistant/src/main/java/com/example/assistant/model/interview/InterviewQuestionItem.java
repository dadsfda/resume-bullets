package com.example.assistant.model.interview;

public record InterviewQuestionItem(
	String id,
	String question,
	String intent,
	String answerGuide
) {
}
