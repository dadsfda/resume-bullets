import { generateInterviewFollowUps, generateInterviewQuestions } from "../../api/interview";
import { extractProjectsFromResume, generateProjectBullets } from "../../api/resume";
import { InputPanel } from "./components/InputPanel";
import { PreviewPanel } from "./components/PreviewPanel";
import { TopBar } from "./components/TopBar";
import styles from "./WorkbenchPage.module.css";
import { useWorkbenchState } from "./useWorkbenchState";

export function WorkbenchPage() {
  const {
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
  } = useWorkbenchState();

  function buildRequestPayload() {
    return {
      targetRole: "FRONTEND" as const,
      readmeText,
      answers: {
        ownership: "",
        problem: "",
        decisions: "",
        outcomes: "",
        extras: ""
      }
    };
  }

  async function handleGenerateBullets() {
    const response = await generateProjectBullets(buildRequestPayload());
    await applyBullets(response.bullets);
  }

  async function handleExtractProjects() {
    const response = await extractProjectsFromResume({ resumeText });
    await applyExtractedProjectText(response.projectText);
  }

  async function handleGenerateInterviewQuestions() {
    const response = await generateInterviewQuestions(buildRequestPayload());
    await applyInterviewQuestions(response.questions);
  }

  async function handleGenerateFollowUps(question: string) {
    const response = await generateInterviewFollowUps({
      ...buildRequestPayload(),
      selectedQuestion: question
    });
    await applyInterviewFollowUps(response.question, response.followUps);
  }

  return (
    <main className={styles.page}>
      <TopBar />
      <section className={styles.workspace}>
        <InputPanel
          mode={mode}
          readmeText={readmeText}
          resumeText={resumeText}
          onModeChange={setMode}
          onReadmeTextChange={setReadmeText}
          onResumeTextChange={setResumeText}
          onGenerateBullets={handleGenerateBullets}
          onExtractProjects={handleExtractProjects}
        />
        <PreviewPanel
          bullets={bullets}
          previewStatus={previewStatus}
          interviewQuestions={interviewQuestions}
          selectedQuestion={selectedQuestion}
          interviewFollowUps={interviewFollowUps}
          onGenerateInterviewQuestions={handleGenerateInterviewQuestions}
          onGenerateFollowUps={handleGenerateFollowUps}
        />
      </section>
    </main>
  );
}
