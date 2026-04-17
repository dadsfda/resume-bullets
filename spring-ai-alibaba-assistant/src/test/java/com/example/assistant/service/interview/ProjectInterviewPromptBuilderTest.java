package com.example.assistant.service.interview;

import com.example.assistant.model.interview.ProjectInterviewFollowUpRequest;
import com.example.assistant.model.resume.FollowupAnswers;
import com.example.assistant.model.resume.ResumeBulletRequest;
import com.example.assistant.model.resume.TargetRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectInterviewPromptBuilderTest {

	@Test
	void shouldBuildChineseQuestionBankPrompt() {
		ResumeBulletRequest request = new ResumeBulletRequest(
			TargetRole.BACKEND,
			"# Campus API\nA backend service for student workflows.",
			new FollowupAnswers("", "", "", "", "")
		);

		String prompt = new ProjectInterviewPromptBuilder()
			.buildQuestionBankPrompt(request, "后端岗位更看重接口设计与稳定性。");

		assertTrue(prompt.contains("请生成 8 道项目技术面试题"));
		assertTrue(prompt.contains("最终输出必须使用简体中文"));
		assertTrue(prompt.contains("目标岗位：后端"));
	}

	@Test
	void shouldBuildChineseFollowUpPrompt() {
		ProjectInterviewFollowUpRequest request = new ProjectInterviewFollowUpRequest(
			TargetRole.FRONTEND,
			"# Study Planner\nA planner app for students with dashboards and reminders.",
			new FollowupAnswers("", "", "", "", ""),
			"你为什么这样设计状态管理？"
		);

		String prompt = new ProjectInterviewPromptBuilder()
			.buildFollowUpPrompt(request, "前端岗位更看重组件拆分与状态管理。");

		assertTrue(prompt.contains("请生成 2 到 3 个递进追问"));
		assertTrue(prompt.contains("当前题目：你为什么这样设计状态管理？"));
		assertTrue(prompt.contains("最终输出必须使用简体中文"));
	}
}
