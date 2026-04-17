package com.example.assistant.model.resume;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResumeBulletRequest(
	@NotNull TargetRole targetRole,
	@Size(min = 30, max = 20000) String readmeText,
	@Valid @NotNull FollowupAnswers answers
) {
}
