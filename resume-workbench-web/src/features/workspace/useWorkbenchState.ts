import { useState } from "react";
import type { InterviewFollowUpItem, InterviewQuestionItem } from "../../api/interview";
import type { AnswerField, InputMode, PreviewStatus, WorkbenchState } from "./types";
import type { FollowupAnswers, TargetRole } from "../../api/resume";

const EMPTY_ANSWERS: FollowupAnswers = {
  ownership: "",
  problem: "",
  decisions: "",
  outcomes: "",
  extras: ""
};

export function useWorkbenchState() {
  const [state, setState] = useState<WorkbenchState>({
    mode: "readme",
    targetRole: "FRONTEND",
    readmeText: "",
    resumeText: "",
    resumeFile: null,
    readmeFileName: "",
    resumeFileName: "",
    answers: EMPTY_ANSWERS,
    bullets: [],
    previewStatus: "idle",
    generateStatus: "",
    generateError: "",
    generating: false,
    extractStatus: "",
    extractError: "",
    extracting: false,
    interviewQuestions: [],
    selectedQuestion: "",
    interviewFollowUps: [],
    interviewStatus: "",
    interviewError: "",
    interviewLoading: false
  });

  const setMode = (mode: InputMode) => setState((current) => ({ ...current, mode }));
  const setTargetRole = (targetRole: TargetRole) => setState((current) => ({ ...current, targetRole }));
  const setReadmeText = (readmeText: string) => setState((current) => ({ ...current, readmeText }));
  const setResumeText = (resumeText: string) => setState((current) => ({ ...current, resumeText }));
  const setReadmeFileName = (readmeFileName: string) => setState((current) => ({ ...current, readmeFileName }));
  const setResumeFile = (resumeFile: File | null) =>
    setState((current) => ({
      ...current,
      resumeFile,
      resumeFileName: resumeFile?.name ?? ""
    }));
  const setAnswer = (field: AnswerField, value: string) =>
    setState((current) => ({
      ...current,
      answers: {
        ...current.answers,
        [field]: value
      }
    }));

  const setGeneratePending = (generateStatus: string) =>
    setState((current) => ({
      ...current,
      generating: true,
      generateError: "",
      generateStatus
    }));

  const applyBullets = (nextBullets: string[]) =>
    setState((current) => ({
      ...current,
      bullets: nextBullets,
      previewStatus: "ready" as PreviewStatus,
      generating: false,
      generateError: "",
      generateStatus: `已生成 ${nextBullets.length} 条项目描述`,
      interviewQuestions: [],
      selectedQuestion: "",
      interviewFollowUps: [],
      interviewStatus: "",
      interviewError: ""
    }));

  const failGenerate = (generateError: string) =>
    setState((current) => ({
      ...current,
      generating: false,
      generateError,
      generateStatus: ""
    }));

  const setExtractPending = (extractStatus: string) =>
    setState((current) => ({
      ...current,
      extracting: true,
      extractError: "",
      extractStatus
    }));

  const applyExtractedProjectText = (projectText: string, message: string, hasProjects: boolean) =>
    setState((current) => ({
      ...current,
      extracting: false,
      readmeText: projectText,
      extractStatus: message,
      extractError: hasProjects ? "" : message
    }));

  const failExtraction = (extractError: string) =>
    setState((current) => ({
      ...current,
      extracting: false,
      extractError,
      extractStatus: ""
    }));

  const setInterviewPending = (interviewStatus: string) =>
    setState((current) => ({
      ...current,
      interviewLoading: true,
      interviewError: "",
      interviewStatus
    }));

  const applyInterviewQuestions = (questions: InterviewQuestionItem[]) =>
    setState((current) => ({
      ...current,
      interviewLoading: false,
      interviewQuestions: questions,
      selectedQuestion: "",
      interviewFollowUps: [],
      interviewStatus: `已生成 ${questions.length} 道技术面试题`,
      interviewError: ""
    }));

  const applyInterviewFollowUps = (question: string, followUps: InterviewFollowUpItem[]) =>
    setState((current) => ({
      ...current,
      interviewLoading: false,
      selectedQuestion: question,
      interviewFollowUps: followUps,
      interviewStatus: `已展开「${question}」的追问`,
      interviewError: ""
    }));

  const failInterview = (interviewError: string) =>
    setState((current) => ({
      ...current,
      interviewLoading: false,
      interviewError,
      interviewStatus: ""
    }));

  return {
    ...state,
    setMode,
    setTargetRole,
    setReadmeText,
    setResumeText,
    setReadmeFileName,
    setResumeFile,
    setAnswer,
    setGeneratePending,
    applyBullets,
    failGenerate,
    setExtractPending,
    applyExtractedProjectText,
    failExtraction,
    setInterviewPending,
    applyInterviewQuestions,
    applyInterviewFollowUps,
    failInterview
  };
}
