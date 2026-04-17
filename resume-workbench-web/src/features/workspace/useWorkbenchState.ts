import { useState } from "react";
import type { InterviewFollowUpItem, InterviewQuestionItem } from "../../api/interview";
import type { InputMode, PreviewStatus } from "./types";

export function useWorkbenchState() {
  const [mode, setMode] = useState<InputMode>("readme");
  const [readmeText, setReadmeText] = useState("");
  const [resumeText, setResumeText] = useState("");
  const [bullets, setBullets] = useState<string[]>([]);
  const [previewStatus, setPreviewStatus] = useState<PreviewStatus>("idle");
  const [interviewQuestions, setInterviewQuestions] = useState<InterviewQuestionItem[]>([]);
  const [selectedQuestion, setSelectedQuestion] = useState("");
  const [interviewFollowUps, setInterviewFollowUps] = useState<InterviewFollowUpItem[]>([]);

  async function applyBullets(nextBullets: string[]) {
    setBullets(nextBullets);
    setPreviewStatus("ready");
    setInterviewQuestions([]);
    setSelectedQuestion("");
    setInterviewFollowUps([]);
  }

  async function applyExtractedProjectText(projectText: string) {
    setReadmeText(projectText);
  }

  async function applyInterviewQuestions(questions: InterviewQuestionItem[]) {
    setInterviewQuestions(questions);
    setSelectedQuestion("");
    setInterviewFollowUps([]);
  }

  async function applyInterviewFollowUps(question: string, followUps: InterviewFollowUpItem[]) {
    setSelectedQuestion(question);
    setInterviewFollowUps(followUps);
  }

  return {
    mode,
    setMode,
    readmeText,
    setReadmeText,
    resumeText,
    setResumeText,
    bullets,
    previewStatus,
    interviewQuestions,
    selectedQuestion,
    interviewFollowUps,
    applyBullets,
    applyExtractedProjectText,
    applyInterviewQuestions,
    applyInterviewFollowUps
  };
}
