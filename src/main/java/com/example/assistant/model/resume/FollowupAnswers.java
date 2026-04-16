package com.example.assistant.model.resume;

import jakarta.validation.constraints.Size;

public record FollowupAnswers(
	@Size(max = 1000) String ownership,
	@Size(max = 1000) String problem,
	@Size(max = 1000) String decisions,
	@Size(max = 1000) String outcomes,
	@Size(max = 1000) String extras
) {
}
