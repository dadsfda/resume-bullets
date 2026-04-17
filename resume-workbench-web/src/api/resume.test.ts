import { afterEach, describe, expect, it, vi } from "vitest";
import { extractProjectsFromResume, generateProjectBullets } from "./resume";

describe("resume api", () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("posts project bullet payload to backend", async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ bullets: ["a", "b"] })
    });
    vi.stubGlobal("fetch", fetchMock);

    await generateProjectBullets({
      targetRole: "FRONTEND",
      readmeText: "project content project content project content",
      answers: {
        ownership: "",
        problem: "",
        decisions: "",
        outcomes: "",
        extras: ""
      }
    });

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining("/api/resume/project-bullets"),
      expect.objectContaining({ method: "POST" })
    );
  });

  it("posts resume extraction form data", async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ hasProjects: true, projectText: "项目A" })
    });
    vi.stubGlobal("fetch", fetchMock);

    await extractProjectsFromResume({ resumeText: "完整简历文本内容" });

    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining("/api/resume/extract-projects"),
      expect.objectContaining({ method: "POST" })
    );
  });
});
