package com.example.assistant.service.interview;

import com.example.assistant.model.interview.ProjectInterviewQuestionsResponse;
import com.example.assistant.model.resume.ResumeBulletRequest;

public interface ProjectInterviewQuestionService {

	ProjectInterviewQuestionsResponse generate(ResumeBulletRequest request);
}
