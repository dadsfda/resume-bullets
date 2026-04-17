import { act, renderHook } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import type { InterviewQuestionItem } from "../../api/interview";
import { useWorkbenchState } from "./useWorkbenchState";

describe("useWorkbenchState", () => {
  it("switches mode and updates text fields", () => {
    const { result } = renderHook(() => useWorkbenchState());

    expect(result.current.mode).toBe("readme");
    expect(result.current.readmeText).toBe("");
    expect(result.current.resumeText).toBe("");

    act(() => {
      result.current.setMode("resume");
      result.current.setReadmeText("项目经历文本");
      result.current.setResumeText("完整简历文本");
      result.current.setTargetRole("BACKEND");
    });

    expect(result.current.mode).toBe("resume");
    expect(result.current.readmeText).toBe("项目经历文本");
    expect(result.current.resumeText).toBe("完整简历文本");
    expect(result.current.targetRole).toBe("BACKEND");
  });

  it("stores generated bullets and resets interview area", () => {
    const { result } = renderHook(() => useWorkbenchState());

    act(() => {
      result.current.applyBullets(["负责前端页面开发", "优化首屏加载性能"]);
    });

    expect(result.current.bullets).toEqual(["负责前端页面开发", "优化首屏加载性能"]);
    expect(result.current.previewStatus).toBe("ready");
    expect(result.current.generateStatus).toContain("已生成");
  });

  it("stores extracted project text and interview questions", () => {
    const { result } = renderHook(() => useWorkbenchState());
    const questions: InterviewQuestionItem[] = [
      {
        id: "q-1",
        question: "你是如何设计前端状态管理的？",
        intent: "考察工程拆分能力",
        answerGuide: "围绕状态来源、同步策略和可维护性展开。"
      }
    ];

    act(() => {
      result.current.applyExtractedProjectText(
        "项目经历\n校园二手交易平台：负责前端页面和搜索流程",
        "已提取项目经历",
        true
      );
      result.current.applyInterviewQuestions(questions);
    });

    expect(result.current.readmeText).toContain("校园二手交易平台");
    expect(result.current.extractStatus).toBe("已提取项目经历");
    expect(result.current.interviewQuestions).toEqual(questions);
  });
});
