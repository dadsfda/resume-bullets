package com.example.assistant.model.interview;

import java.util.List;

public record ProjectInterviewQuestionsResponse(
	List<InterviewQuestionItem> questions
) {
}
