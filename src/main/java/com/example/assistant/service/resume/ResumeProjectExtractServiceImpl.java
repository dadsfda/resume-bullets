package com.example.assistant.service.resume;

import com.example.assistant.model.resume.ResumeProjectExtractResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResumeProjectExtractServiceImpl implements ResumeProjectExtractService {

	private static final List<String> START_MARKERS = List.of("项目经历", "项目经验", "Projects", "PROJECTS");
	private static final List<String> END_MARKERS = List.of("教育经历", "实习经历", "技能", "技能清单", "校园经历", "获奖经历");

	@Override
	public ResumeProjectExtractResponse extract(String resumeText) {
		String normalized = resumeText == null ? "" : resumeText.trim();
		if (normalized.isBlank()) {
			return new ResumeProjectExtractResponse("", "TEXT", false, "未提供可提取的简历内容。");
		}

		String projectText = extractProjectText(normalized);
		boolean hasProjects = !projectText.isBlank();
		String message = hasProjects
			? "已提取到项目经历，请确认后继续优化。"
			: "暂未识别到明确的项目经历，请手动补充后继续。";

		return new ResumeProjectExtractResponse(projectText, "TEXT", hasProjects, message);
	}

	private String extractProjectText(String resumeText) {
		int startIndex = START_MARKERS.stream()
			.map(resumeText::indexOf)
			.filter(index -> index >= 0)
			.min(Integer::compareTo)
			.orElse(-1);
		if (startIndex < 0) {
			return "";
		}

		String sliced = resumeText.substring(startIndex).trim();
		int endIndex = END_MARKERS.stream()
			.map(sliced::indexOf)
			.filter(index -> index > 0)
			.min(Integer::compareTo)
			.orElse(-1);

		return endIndex < 0 ? sliced : sliced.substring(0, endIndex).trim();
	}
}
