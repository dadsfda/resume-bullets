import { postJson } from "./client";
import type { FollowupAnswers, TargetRole } from "./resume";

export interface InterviewQuestionItem {
  id: string;
  question: string;
  intent: string;
  answerGuide: string;
}

export interface InterviewFollowUpItem {
  question: string;
  intent: string;
  answerGuide: string;
}

export interface InterviewRequestBase {
  targetRole: TargetRole;
  readmeText: string;
  answers: FollowupAnswers;
}

export interface ProjectInterviewQuestionsResponse {
  questions: InterviewQuestionItem[];
}

export interface ProjectInterviewFollowUpRequest extends InterviewRequestBase {
  selectedQuestion: string;
}

export interface ProjectInterviewFollowUpResponse {
  question: string;
  followUps: InterviewFollowUpItem[];
}

export function generateInterviewQuestions(payload: InterviewRequestBase) {
  return postJson<ProjectInterviewQuestionsResponse>("/api/interview/project-questions", payload);
}

export function generateInterviewFollowUps(payload: ProjectInterviewFollowUpRequest) {
  return postJson<ProjectInterviewFollowUpResponse>("/api/interview/project-questions/follow-up", payload);
}
