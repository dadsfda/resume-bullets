import type { FollowupAnswers, TargetRole } from "../../api/resume";
import type { InterviewFollowUpItem, InterviewQuestionItem } from "../../api/interview";

export type InputMode = "readme" | "resume";
export type PreviewStatus = "idle" | "ready";

export type AnswerField = keyof FollowupAnswers;

export interface WorkbenchState {
  mode: InputMode;
  targetRole: TargetRole;
  readmeText: string;
  resumeText: string;
  resumeFile: File | null;
  readmeFileName: string;
  resumeFileName: string;
  answers: FollowupAnswers;
  bullets: string[];
  previewStatus: PreviewStatus;
  generateStatus: string;
  generateError: string;
  generating: boolean;
  extractStatus: string;
  extractError: string;
  extracting: boolean;
  interviewQuestions: InterviewQuestionItem[];
  selectedQuestion: string;
  interviewFollowUps: InterviewFollowUpItem[];
  interviewStatus: string;
  interviewError: string;
  interviewLoading: boolean;
}
