package com.example.assistant.model.interview;

import java.util.List;

public record ProjectInterviewFollowUpResponse(
	String question,
	List<InterviewFollowUpItem> followUps
) {
}
