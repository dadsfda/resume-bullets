package com.example.assistant.service.interview;

import com.example.assistant.advisor.MyLoggerAdvisor;
import com.example.assistant.model.interview.InterviewQuestionItem;
import com.example.assistant.model.interview.ProjectInterviewQuestionsResponse;
import com.example.assistant.model.resume.ResumeBulletRequest;
import com.example.assistant.service.resume.ResumeRagContextService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectInterviewQuestionServiceImpl implements ProjectInterviewQuestionService {

	private final ChatModel chatModel;
	private final MyLoggerAdvisor myLoggerAdvisor;
	private final ProjectInterviewPromptBuilder promptBuilder;
	private final ResumeRagContextService ragContextService;

	public ProjectInterviewQuestionServiceImpl(ChatModel chatModel,
			MyLoggerAdvisor myLoggerAdvisor,
			ProjectInterviewPromptBuilder promptBuilder,
			ResumeRagContextService ragContextService) {
		this.chatModel = chatModel;
		this.myLoggerAdvisor = myLoggerAdvisor;
		this.promptBuilder = promptBuilder;
		this.ragContextService = ragContextService;
	}

	@Override
	public ProjectInterviewQuestionsResponse generate(ResumeBulletRequest request) {
		String roleContext = ragContextService.loadContext(request.targetRole());
		String prompt = promptBuilder.buildQuestionBankPrompt(request, roleContext);
		String response = ChatClient.create(chatModel)
			.prompt(prompt)
			.advisors(advisorSpec -> advisorSpec.advisors(myLoggerAdvisor))
			.call()
			.content();

		return new ProjectInterviewQuestionsResponse(parseQuestions(response));
	}

	private List<InterviewQuestionItem> parseQuestions(String response) {
		List<InterviewQuestionItem> items = new ArrayList<>();
		String[] blocks = response.split("Q\\d+:");
		int index = 1;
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
			items.add(new InterviewQuestionItem("q" + index++, question, intent, guide));
		}
		return items;
	}
}
