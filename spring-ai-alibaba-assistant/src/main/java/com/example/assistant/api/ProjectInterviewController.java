package com.example.assistant.api;

import com.example.assistant.model.interview.ProjectInterviewFollowUpRequest;
import com.example.assistant.model.interview.ProjectInterviewFollowUpResponse;
import com.example.assistant.model.interview.ProjectInterviewQuestionsResponse;
import com.example.assistant.model.resume.ResumeBulletRequest;
import com.example.assistant.service.interview.ProjectInterviewFollowUpService;
import com.example.assistant.service.interview.ProjectInterviewQuestionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interview")
public class ProjectInterviewController {

	private final ProjectInterviewQuestionService projectInterviewQuestionService;
	private final ProjectInterviewFollowUpService projectInterviewFollowUpService;

	public ProjectInterviewController(ProjectInterviewQuestionService projectInterviewQuestionService,
			ProjectInterviewFollowUpService projectInterviewFollowUpService) {
		this.projectInterviewQuestionService = projectInterviewQuestionService;
		this.projectInterviewFollowUpService = projectInterviewFollowUpService;
	}

	@PostMapping("/project-questions")
	public ProjectInterviewQuestionsResponse generateQuestions(@Valid @RequestBody ResumeBulletRequest request) {
		return projectInterviewQuestionService.generate(request);
	}

	@PostMapping("/project-questions/follow-up")
	public ProjectInterviewFollowUpResponse generateFollowUps(@Valid @RequestBody ProjectInterviewFollowUpRequest request) {
		return projectInterviewFollowUpService.generate(request);
	}
}
