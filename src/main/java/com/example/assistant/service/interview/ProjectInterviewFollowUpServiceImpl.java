package com.example.assistant.service.interview;

import com.example.assistant.advisor.MyLoggerAdvisor;
import com.example.assistant.model.interview.InterviewFollowUpItem;
import com.example.assistant.model.interview.ProjectInterviewFollowUpRequest;
import com.example.assistant.model.interview.ProjectInterviewFollowUpResponse;
import com.example.assistant.service.resume.ResumeRagContextService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectInterviewFollowUpServiceImpl implements ProjectInterviewFollowUpService {

	private final ChatModel chatModel;
	private final MyLoggerAdvisor myLoggerAdvisor;
	private final ProjectInterviewPromptBuilder promptBuilder;
	private final ResumeRagContextService ragContextService;

	public ProjectInterviewFollowUpServiceImpl(ChatModel chatModel,
			MyLoggerAdvisor myLoggerAdvisor,
			ProjectInterviewPromptBuilder promptBuilder,
			ResumeRagContextService ragContextService) {
		this.chatModel = chatModel;
		this.myLoggerAdvisor = myLoggerAdvisor;
		this.promptBuilder = promptBuilder;
		this.ragContextService = ragContextService;
	}

	@Override
	public ProjectInterviewFollowUpResponse generate(ProjectInterviewFollowUpRequest request) {
		String roleContext = ragContextService.loadContext(request.targetRole());
		String prompt = promptBuilder.buildFollowUpPrompt(request, roleContext);
		String response = ChatClient.create(chatModel)
			.prompt(prompt)
			.advisors(advisorSpec -> advisorSpec.advisors(myLoggerAdvisor))
			.call()
			.content();

		return new ProjectInterviewFollowUpResponse(request.selectedQuestion(), parseFollowUps(response));
	}

	private List<InterviewFollowUpItem> parseFollowUps(String response) {
		List<InterviewFollowUpItem> items = new ArrayList<>();
		String[] blocks = response.split("F\\d+:");
		for (String block : blocks) {
			String trimmed = block.trim();
			if (trimmed.isBlank()) {
				continue;
			}
			String[] lines = trimmed.split("\\R");
			String question = lines[0].trim();
			String intent = "";
			String guide = "";
			for (String line : lines) {
				if (line.startsWith("Intent:")) {
					intent = line.substring("Intent:".length()).trim();
				}
				if (line.startsWith("Guide:")) {
					guide = line.substring("Guide:".length()).trim();
				}
			}
			items.add(new InterviewFollowUpItem(question, intent, guide));
		}
		return items;
	}
}
