package com.example.assistant.service.interview;

import com.example.assistant.model.interview.ProjectInterviewFollowUpRequest;
import com.example.assistant.model.resume.ResumeBulletRequest;
import com.example.assistant.model.resume.TargetRole;
import org.springframework.stereotype.Component;

@Component
public class ProjectInterviewPromptBuilder {

	public String buildQuestionBankPrompt(ResumeBulletRequest request, String roleContext) {
		return """
			你是一名项目技术面试官，正在基于候选人的项目材料生成技术面试题库。
			请严格遵守以下规则：
			1. 请生成 8 道项目技术面试题。
			2. 最终输出必须使用简体中文。
			3. 保留必要的技术名词英文写法。
			4. 每道题必须包含：题目、考察点、回答思路。
			5. 不要编造 README 或补充信息中不存在的内容。
			6. 问题要贴近真实项目面，不要泛泛而谈。

			目标岗位：%s
			岗位上下文：%s

			README / 项目文档：
			%s

			候选人补充信息：
			- 负责部分：%s
			- 解决问题：%s
			- 技术决策：%s
			- 项目结果：%s
			- 其他补充：%s

			请按以下格式输出：
			Q1: ...
			Intent: ...
			Guide: ...
			""".formatted(
			roleLabel(request.targetRole()),
			blankToEmpty(roleContext),
			request.readmeText(),
			blankToEmpty(request.answers().ownership()),
			blankToEmpty(request.answers().problem()),
			blankToEmpty(request.answers().decisions()),
			blankToEmpty(request.answers().outcomes()),
			blankToEmpty(request.answers().extras())
		);
	}

	public String buildFollowUpPrompt(ProjectInterviewFollowUpRequest request, String roleContext) {
		return """
			你是一名项目技术面试官，正在围绕一道项目技术题继续深挖追问。
			请严格遵守以下规则：
			1. 请生成 2 到 3 个递进追问。
			2. 最终输出必须使用简体中文。
			3. 每个追问必须包含：问题、考察点、回答思路。
			4. 追问要基于原题与项目材料展开，不能脱离上下文。
			5. 回答思路只给方向，不写成长篇标准答案。

			目标岗位：%s
			岗位上下文：%s
			当前题目：%s

			README / 项目文档：
			%s

			候选人补充信息：
			- 负责部分：%s
			- 解决问题：%s
			- 技术决策：%s
			- 项目结果：%s
			- 其他补充：%s

			请按以下格式输出：
			F1: ...
			Intent: ...
			Guide: ...
			""".formatted(
			roleLabel(request.targetRole()),
			blankToEmpty(roleContext),
			request.selectedQuestion(),
			request.readmeText(),
			blankToEmpty(request.answers().ownership()),
			blankToEmpty(request.answers().problem()),
			blankToEmpty(request.answers().decisions()),
			blankToEmpty(request.answers().outcomes()),
			blankToEmpty(request.answers().extras())
		);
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
