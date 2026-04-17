package com.example.assistant.service.resume;

import com.example.assistant.model.resume.TargetRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResumeRagContextServiceTest {

	@Test
	void shouldReturnChineseRoleGuidanceWithoutMedicalContent() {
		ResumeRagContextService service = new ResumeRagContextService();

		String context = service.loadContext(TargetRole.FRONTEND);

		assertTrue(context.contains("前端岗位的项目描述应更强调"));
		assertFalse(context.toLowerCase().contains("medical"));
		assertFalse(context.toLowerCase().contains("doctor"));
	}
}
