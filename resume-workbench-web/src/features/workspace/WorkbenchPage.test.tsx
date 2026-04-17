import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import App from "../../app/App";
import * as interviewApi from "../../api/interview";
import * as resumeApi from "../../api/resume";

vi.mock("../../api/resume", async () => {
  const actual = await vi.importActual<typeof import("../../api/resume")>("../../api/resume");
  return {
    ...actual,
    generateProjectBullets: vi.fn(),
    extractProjectsFromResume: vi.fn()
  };
});

vi.mock("../../api/interview", async () => {
  const actual = await vi.importActual<typeof import("../../api/interview")>("../../api/interview");
  return {
    ...actual,
    generateInterviewQuestions: vi.fn(),
    generateInterviewFollowUps: vi.fn()
  };
});

describe("App", () => {
  beforeEach(() => {
    vi.mocked(resumeApi.generateProjectBullets).mockResolvedValue({
      bullets: ["负责前端页面开发", "优化首屏加载性能"]
    });
    vi.mocked(resumeApi.extractProjectsFromResume).mockResolvedValue({
      hasProjects: true,
      projectText: "项目经历\n校园二手交易平台：负责前端页面和搜索流程",
      message: "已提取项目经历",
      sourceType: "TEXT"
    });
    vi.mocked(interviewApi.generateInterviewQuestions).mockResolvedValue({
      questions: [
        {
          id: "q-1",
          question: "你是如何设计前端状态管理的？",
          intent: "考察工程拆分能力",
          answerGuide: "围绕状态来源、同步策略和可维护性展开。"
        }
      ]
    });
    vi.mocked(interviewApi.generateInterviewFollowUps).mockResolvedValue({
      question: "你是如何设计前端状态管理的？",
      followUps: [
        {
          question: "如果数据结构继续变复杂，你会怎么拆？",
          intent: "继续追问扩展性",
          answerGuide: "说明模块边界和演进策略。"
        }
      ]
    });
  });

  it("renders workbench shell title", () => {
    render(<App />);

    expect(screen.getByText("项目经历优化台")).toBeInTheDocument();
    expect(screen.getByText("把项目经历整理成更适合投递的表达")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "README / 项目文档" })).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "简历提取项目经历" })).toBeInTheDocument();
    expect(screen.getByText("输入工作台")).toBeInTheDocument();
    expect(screen.getByText("实时预览")).toBeInTheDocument();
  });

  it("switches input mode from readme to resume", () => {
    render(<App />);

    fireEvent.click(screen.getByRole("button", { name: "简历提取项目经历" }));

    expect(screen.getByText("简历提取入口")).toBeInTheDocument();
    expect(screen.getByText("上传简历或粘贴简历文本，先提取项目经历，再进入优化流程。")).toBeInTheDocument();
  });

  it("generates bullets and shows them in preview panel", async () => {
    render(<App />);

    fireEvent.change(screen.getByLabelText("项目文档文本"), {
      target: { value: "这是一个用于校招投递的项目文档内容，包含功能、职责和结果。" }
    });

    fireEvent.click(screen.getByRole("button", { name: "生成项目描述" }));

    await waitFor(() => {
      expect(screen.getByText("负责前端页面开发")).toBeInTheDocument();
      expect(screen.getByText("优化首屏加载性能")).toBeInTheDocument();
    });
  });

  it("extracts project text from resume mode and fills the editor", async () => {
    render(<App />);

    fireEvent.click(screen.getByRole("button", { name: "简历提取项目经历" }));
    fireEvent.change(screen.getByLabelText("简历文本"), {
      target: { value: "完整简历内容，包含项目经历和教育背景。" }
    });
    fireEvent.click(screen.getByRole("button", { name: "提取项目经历" }));

    await waitFor(() => {
      const extractedField = screen.getByLabelText("提取后的项目文档") as HTMLTextAreaElement;
      expect(extractedField.value).toBe("项目经历\n校园二手交易平台：负责前端页面和搜索流程");
    });
  });

  it("shows interview questions after bullets are ready", async () => {
    render(<App />);

    fireEvent.change(screen.getByLabelText("项目文档文本"), {
      target: { value: "这是一个用于校招投递的项目文档内容，包含功能、职责和结果。" }
    });
    fireEvent.click(screen.getByRole("button", { name: "生成项目描述" }));

    await waitFor(() => {
      expect(screen.getByText("负责前端页面开发")).toBeInTheDocument();
    });

    fireEvent.click(screen.getByRole("button", { name: "生成技术面试题" }));

    await waitFor(() => {
      expect(screen.getByText("你是如何设计前端状态管理的？")).toBeInTheDocument();
      expect(screen.getByText("考察工程拆分能力")).toBeInTheDocument();
    });
  });
});
