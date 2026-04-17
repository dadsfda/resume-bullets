package com.example.assistant.service.interview;

import com.example.assistant.model.interview.ProjectInterviewFollowUpRequest;
import com.example.assistant.model.interview.ProjectInterviewFollowUpResponse;

public interface ProjectInterviewFollowUpService {

	ProjectInterviewFollowUpResponse generate(ProjectInterviewFollowUpRequest request);
}
