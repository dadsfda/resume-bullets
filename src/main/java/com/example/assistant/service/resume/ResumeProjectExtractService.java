package com.example.assistant.service.resume;

import com.example.assistant.model.resume.ResumeProjectExtractResponse;

public interface ResumeProjectExtractService {

	ResumeProjectExtractResponse extract(String resumeText);
}
