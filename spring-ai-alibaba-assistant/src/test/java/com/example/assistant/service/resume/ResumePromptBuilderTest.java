package com.example.assistant.service.resume;

import com.example.assistant.model.resume.FollowupAnswers;
import com.example.assistant.model.resume.ResumeBulletRequest;
import com.example.assistant.model.resume.TargetRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ResumePromptBuilderTest {

	@Test
	void shouldUseChinesePromptAndRoleGuidance() {
		ResumeBulletRequest request = new ResumeBulletRequest(
			TargetRole.BACKEND,
			"# Campus API\nA backend service for student workflows.",
			new FollowupAnswers(
				"Built auth and course APIs",
				"Students needed one place to access campus services",
				"Used JWT and caching to improve response speed",
				"Delivered a stable demo version",
				""
			)
		);

		String prompt = new ResumePromptBuilder().build(request, "");

		assertTrue(prompt.contains("你是一名简历优化助手"));
		assertTrue(prompt.contains("目标岗位：后端"));
		assertTrue(prompt.contains("禁止编造不存在的数据指标"));
		assertTrue(prompt.contains("突出接口设计、数据流转、稳定性"));
		assertTrue(prompt.contains("最终输出必须使用简体中文"));
	}

	@Test
	void shouldHandleBlankFollowupAnswers() {
		ResumeBulletRequest request = new ResumeBulletRequest(
			TargetRole.FRONTEND,
			"# Study Planner\nA planner app for students with dashboards and reminders.",
			new FollowupAnswers("", "", "", "", "")
		);

		String prompt = new ResumePromptBuilder().build(request, "");

		assertTrue(prompt.contains("README / 项目文档："));
		assertTrue(prompt.contains("- 你负责的部分："));
		assertTrue(prompt.contains("- 项目结果或效果："));
		assertTrue(prompt.contains("如果追问信息为空，就仅根据 README / 项目文档生成"));
	}
}
