package com.example.assistant.service.resume;

import com.example.assistant.advisor.MyLoggerAdvisor;
import com.example.assistant.model.resume.ResumeBulletRequest;
import com.example.assistant.model.resume.ResumeBulletResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class ResumeBulletService {

	private final ChatModel chatModel;
	private final MyLoggerAdvisor myLoggerAdvisor;
	private final ResumePromptBuilder promptBuilder;
	private final ResumeRagContextService ragContextService;

	public ResumeBulletService(ChatModel chatModel,
			MyLoggerAdvisor myLoggerAdvisor,
			ResumePromptBuilder promptBuilder,
			ResumeRagContextService ragContextService) {
		this.chatModel = chatModel;
		this.myLoggerAdvisor = myLoggerAdvisor;
		this.promptBuilder = promptBuilder;
		this.ragContextService = ragContextService;
	}

	public ResumeBulletResponse generate(ResumeBulletRequest request) {
		// 岗位上下文只做表达增强，不负责补充 README 中没有出现的项目事实。
		String ragContext = ragContextService.loadContext(request.targetRole());
		String prompt = promptBuilder.build(request, ragContext);

		String response = ChatClient.create(chatModel)
			.prompt(prompt)
			.advisors(advisorSpec -> advisorSpec.advisors(myLoggerAdvisor))
			.call()
			.content();

		// 对模型输出做一层兜底清洗，把编号、短横线等列表前缀去掉，统一返回纯文本 bullet。
		return new ResumeBulletResponse(
			Arrays.stream(response.split("\\R"))
				.map(line -> line.replaceFirst("^[\\-\\d\\.\\s]+", "").trim())
				.filter(line -> !line.isBlank())
				.limit(5)
				.toList()
		);
	}
}
