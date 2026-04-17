import { afterEach, describe, expect, it, vi } from "vitest";
import { generateInterviewFollowUps, generateInterviewQuestions } from "./interview";

const baseRequest = {
  targetRole: "FRONTEND" as const,
  readmeText: "project content project content project content",
  answers: {
    ownership: "",
    problem: "",
    decisions: "",
    outcomes: "",
    extras: ""
  }
};

describe("interview api", () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("posts project question payload to backend", async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ questions: [] })
    });
    vi.stubGlobal("fetch", fetchMock);

    await generateInterviewQuestions(baseRequest);

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining("/api/interview/project-questions"),
      expect.objectContaining({ method: "POST" })
    );
  });

  it("posts follow-up payload to backend", async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ question: "Q", followUps: [] })
    });
    vi.stubGlobal("fetch", fetchMock);

    await generateInterviewFollowUps({
      ...baseRequest,
      selectedQuestion: "请介绍一下项目架构。"
    });

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining("/api/interview/project-questions/follow-up"),
      expect.objectContaining({ method: "POST" })
    );
  });
});
