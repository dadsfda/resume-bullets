package com.example.assistant.service.resume;

import com.example.assistant.model.resume.ResumeProjectExtractResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResumeProjectExtractServiceTest {

	@Test
	void shouldExtractProjectSectionFromResumeText() {
		ResumeProjectExtractService service = new ResumeProjectExtractServiceImpl();

		ResumeProjectExtractResponse response = service.extract("""
			教育经历
			某某大学 计算机硕士
			项目经历
			校园二手交易平台：负责商品发布、搜索和订单模块
			智能问答助手：负责 RAG 检索与对话接口
			技能清单
			Java Spring Boot Redis
			""");

		assertTrue(response.hasProjects());
		assertTrue(response.projectText().contains("校园二手交易平台"));
		assertTrue(response.projectText().contains("智能问答助手"));
	}

	@Test
	void shouldReturnFalseWhenProjectSectionIsMissing() {
		ResumeProjectExtractService service = new ResumeProjectExtractServiceImpl();

		ResumeProjectExtractResponse response = service.extract("""
			教育经历
			某某大学 计算机硕士
			技能清单
			Java Spring Boot Redis
			""");

		assertFalse(response.hasProjects());
	}
}
