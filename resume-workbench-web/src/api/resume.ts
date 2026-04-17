import { postFormData, postJson } from "./client";

export type TargetRole = "FRONTEND" | "BACKEND" | "FULLSTACK" | "AI_APPLICATION";

export interface FollowupAnswers {
  ownership: string;
  problem: string;
  decisions: string;
  outcomes: string;
  extras: string;
}

export interface ResumeBulletRequest {
  targetRole: TargetRole;
  readmeText: string;
  answers: FollowupAnswers;
}

export interface ResumeBulletResponse {
  bullets: string[];
}

export interface ResumeProjectExtractRequest {
  resumeFile?: File;
  resumeText?: string;
}

export interface ResumeProjectExtractResponse {
  projectText: string;
  sourceType: string;
  hasProjects: boolean;
  message: string;
}

export function generateProjectBullets(payload: ResumeBulletRequest) {
  return postJson<ResumeBulletResponse>("/api/resume/project-bullets", payload);
}

export function extractProjectsFromResume(payload: ResumeProjectExtractRequest) {
  const formData = new FormData();

  if (payload.resumeFile) {
    formData.append("resumeFile", payload.resumeFile);
  }

  if (payload.resumeText) {
    formData.append("resumeText", payload.resumeText);
  }

  return postFormData<ResumeProjectExtractResponse>("/api/resume/extract-projects", formData);
}
