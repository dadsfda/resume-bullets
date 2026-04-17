package com.example.assistant.service.resume;

import com.example.assistant.model.resume.TargetRole;
import org.springframework.stereotype.Service;

@Service
public class ResumeRagContextService {

	// 第一版先用固定岗位指导语，避免直接复用当前 medical demo 的向量知识库。
	public String loadContext(TargetRole role) {
		return switch (role) {
			case FRONTEND -> "前端岗位的项目描述应更强调组件拆分、页面交互、状态管理、可维护性以及性能优化。";
			case BACKEND -> "后端岗位的项目描述应更强调接口设计、数据处理、服务稳定性、缓存策略和系统取舍。";
			case FULLSTACK -> "全栈岗位的项目描述应更强调端到端负责能力、前后端协同、联调整合和部署上线。";
			case AI_APPLICATION -> "AI 应用岗位的项目描述应更强调模型接入、提示词设计、工作流编排、效果评估与产品落地。";
		};
	}
}
