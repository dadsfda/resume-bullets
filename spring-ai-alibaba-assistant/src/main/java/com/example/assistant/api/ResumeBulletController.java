package com.example.assistant.api;

import com.example.assistant.model.resume.ResumeBulletRequest;
import com.example.assistant.model.resume.ResumeBulletResponse;
import com.example.assistant.service.resume.ResumeBulletService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resume")
public class ResumeBulletController {

	private final ResumeBulletService resumeBulletService;

	public ResumeBulletController(ResumeBulletService resumeBulletService) {
		this.resumeBulletService = resumeBulletService;
	}

	// 独立的简历项目描述生成入口，不复用通用 /api/chat，避免把业务逻辑混进聊天主链路。
	@PostMapping("/project-bullets")
	public ResumeBulletResponse generate(@Valid @RequestBody ResumeBulletRequest request) {
		return resumeBulletService.generate(request);
	}
}
