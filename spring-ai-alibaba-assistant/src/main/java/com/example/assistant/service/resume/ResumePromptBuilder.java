package com.example.assistant.service.resume;

import com.example.assistant.model.resume.FollowupAnswers;
import com.example.assistant.model.resume.ResumeBulletRequest;
import com.example.assistant.model.resume.TargetRole;
import org.springframework.stereotype.Component;

@Component
public class ResumePromptBuilder {

	// 把 README、追问答案和岗位偏好统一拼成一个中文 prompt，避免控制器和服务层散落提示词逻辑。
	public String build(ResumeBulletRequest request, String ragContext) {
		FollowupAnswers answers = request.answers();
		return """
			你是一名简历优化助手，正在帮助学生开发者把项目经历整理成适合求职的简历项目描述。
			请严格按照下面要求输出：
			1. 生成 3 到 5 条简历 bullet points。
			2. 最终输出必须使用简体中文。
			3. 保留必要的技术名词英文写法，例如 React、Spring Boot、Redis、RAG。
			4. 每条描述都要简洁、像简历项目经历，而不是聊天解释。
			5. 优先突出实现内容、工程取舍、技术难点和实际效果。
			6. 禁止编造不存在的数据指标、职责或结果。
			7. 如果追问信息为空，就仅根据 README / 项目文档生成，不要因为信息缺失而拒绝输出。

			目标岗位：%s
			岗位表达重点：%s

			岗位补充上下文：
			%s

			README / 项目文档：
			%s

			候选人补充信息：
			- 你负责的部分：%s
			- 项目解决的问题：%s
			- 技术决策或难点：%s
			- 项目结果或效果：%s
			- 其他补充：%s
			""".formatted(
			roleLabel(request.targetRole()),
			roleGuidance(request.targetRole()),
			blankToEmpty(ragContext),
			request.readmeText(),
			blankToEmpty(answers.ownership()),
			blankToEmpty(answers.problem()),
			blankToEmpty(answers.decisions()),
			blankToEmpty(answers.outcomes()),
			blankToEmpty(answers.extras())
		);
	}

	// 这里放的是“岗位表达偏好”，不是项目事实本身，用来引导模型突出不同岗位最看重的点。
	private String roleGuidance(TargetRole role) {
		return switch (role) {
			case FRONTEND -> "突出界面实现、交互体验、状态管理、组件设计和性能优化。";
			case BACKEND -> "突出接口设计、数据流转、稳定性、缓存策略和系统取舍。";
			case FULLSTACK -> "突出跨前后端的完整链路负责能力、系统集成和部署落地。";
			case AI_APPLICATION -> "突出模型接入、提示词设计、工作流编排、效果评估和 AI 产品化能力。";
		};
	}

	private String roleLabel(TargetRole role) {
		return switch (role) {
			case FRONTEND -> "前端";
			case BACKEND -> "后端";
			case FULLSTACK -> "全栈";
			case AI_APPLICATION -> "AI 应用";
		};
	}

	private String blankToEmpty(String value) {
		return value == null ? "" : value.trim();
	}
}
