import { generateInterviewFollowUps, generateInterviewQuestions } from "../../api/interview";
import { extractProjectsFromResume, generateProjectBullets } from "../../api/resume";
import type { AnswerField } from "./types";
import { InputPanel } from "./components/InputPanel";
import { PreviewPanel } from "./components/PreviewPanel";
import { TopBar } from "./components/TopBar";
import styles from "./WorkbenchPage.module.css";
import { useWorkbenchState } from "./useWorkbenchState";

async function readUploadedTextFile(file: File) {
  if (typeof file.text === "function") {
    return file.text();
  }

  return new Promise<string>((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(typeof reader.result === "string" ? reader.result : "");
    reader.onerror = () => reject(new Error("读取上传文件失败"));
    reader.readAsText(file);
  });
}

export function WorkbenchPage() {
  const {
    mode,
    setMode,
    targetRole,
    setTargetRole,
    answers,
    setAnswer,
    readmeText,
    setReadmeText,
    resumeText,
    setResumeText,
    resumeFile,
    readmeFileName,
    setReadmeFileName,
    resumeFileName,
    setResumeFile,
    bullets,
    previewStatus,
    generateStatus,
    generateError,
    generating,
    extractStatus,
    extractError,
    extracting,
    interviewQuestions,
    selectedQuestion,
    interviewFollowUps,
    interviewStatus,
    interviewError,
    interviewLoading,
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
  } = useWorkbenchState();

  function buildRequestPayload() {
    return {
      targetRole,
      readmeText,
      answers
    };
  }

  async function handleReadmeFileSelect(file: File | null) {
    if (!file) {
      setReadmeFileName("");
      return;
    }

    const content = await readUploadedTextFile(file);
    setReadmeFileName(file.name);
    setReadmeText(content);
  }

  function handleResumeFileSelect(file: File | null) {
    setResumeFile(file);
  }

  function handleAnswerChange(field: AnswerField, value: string) {
    setAnswer(field, value);
  }

  async function handleGenerateBullets() {
    const normalizedReadme = readmeText.trim();
    if (normalizedReadme.length < 30) {
      failGenerate("请先上传 README，或粘贴不少于 30 个字符的项目文档内容。");
      return;
    }

    setGeneratePending("正在分析项目内容并生成简历表达...");

    try {
      const response = await generateProjectBullets(buildRequestPayload());
      applyBullets(response.bullets);
    } catch (error) {
      failGenerate(error instanceof Error ? error.message : "生成项目描述失败");
    }
  }

  async function handleExtractProjects() {
    if (!resumeFile && !resumeText.trim()) {
      failExtraction("请上传 Word 简历，或粘贴完整简历文本。");
      return;
    }

    setExtractPending("正在识别简历中的项目经历...");

    try {
      const response = await extractProjectsFromResume({
        resumeFile: resumeFile ?? undefined,
        resumeText: resumeFile ? "" : resumeText
      });
      applyExtractedProjectText(response.projectText, response.message, response.hasProjects);
    } catch (error) {
      failExtraction(error instanceof Error ? error.message : "项目经历提取失败");
    }
  }

  async function handleGenerateInterviewQuestions() {
    if (!readmeText.trim()) {
      failInterview("请先生成项目描述，再继续生成技术面试题。");
      return;
    }

    setInterviewPending("正在生成项目技术面试题...");

    try {
      const response = await generateInterviewQuestions(buildRequestPayload());
      applyInterviewQuestions(response.questions);
    } catch (error) {
      failInterview(error instanceof Error ? error.message : "技术面试题生成失败");
    }
  }

  async function handleGenerateFollowUps(question: string) {
    setInterviewPending("正在展开这道题的进一步追问...");

    try {
      const response = await generateInterviewFollowUps({
        ...buildRequestPayload(),
        selectedQuestion: question
      });
      applyInterviewFollowUps(response.question, response.followUps);
    } catch (error) {
      failInterview(error instanceof Error ? error.message : "继续追问失败");
    }
  }

  return (
    <main className={styles.page}>
      <TopBar />
      <section className={styles.workspace}>
        <InputPanel
          mode={mode}
          targetRole={targetRole}
          answers={answers}
          readmeText={readmeText}
          resumeText={resumeText}
          readmeFileName={readmeFileName}
          resumeFileName={resumeFileName}
          generateStatus={generateStatus}
          generateError={generateError}
          generating={generating}
          extractStatus={extractStatus}
          extractError={extractError}
          extracting={extracting}
          onModeChange={setMode}
          onTargetRoleChange={setTargetRole}
          onAnswerChange={handleAnswerChange}
          onReadmeTextChange={setReadmeText}
          onResumeTextChange={setResumeText}
          onReadmeFileSelect={handleReadmeFileSelect}
          onResumeFileSelect={handleResumeFileSelect}
          onGenerateBullets={handleGenerateBullets}
          onExtractProjects={handleExtractProjects}
        />
        <PreviewPanel
          bullets={bullets}
          previewStatus={previewStatus}
          generateStatus={generateStatus}
          generateError={generateError}
          interviewQuestions={interviewQuestions}
          interviewStatus={interviewStatus}
          interviewError={interviewError}
          interviewLoading={interviewLoading}
          selectedQuestion={selectedQuestion}
          interviewFollowUps={interviewFollowUps}
          onGenerateInterviewQuestions={handleGenerateInterviewQuestions}
          onGenerateFollowUps={handleGenerateFollowUps}
        />
      </section>
    </main>
  );
}
