import type { InterviewFollowUpItem, InterviewQuestionItem } from "../../api/interview";

export type InputMode = "readme" | "resume";
export type PreviewStatus = "idle" | "ready";

export interface WorkbenchState {
  mode: InputMode;
  readmeText: string;
  resumeText: string;
  bullets: string[];
  previewStatus: PreviewStatus;
  interviewQuestions: InterviewQuestionItem[];
  selectedQuestion: string;
  interviewFollowUps: InterviewFollowUpItem[];
}
