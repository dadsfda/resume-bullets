package com.example.assistant.model.interview;

import com.example.assistant.model.resume.FollowupAnswers;
import com.example.assistant.model.resume.TargetRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProjectInterviewFollowUpRequest(
	@NotNull TargetRole targetRole,
	@Size(min = 30, max = 20000) String readmeText,
	@Valid @NotNull FollowupAnswers answers,
	@NotBlank @Size(max = 500) String selectedQuestion
) {
}
