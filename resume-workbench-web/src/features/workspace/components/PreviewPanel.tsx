import type { InterviewFollowUpItem, InterviewQuestionItem } from "../../../api/interview";
import { EmptyPreviewState } from "./EmptyPreviewState";
import styles from "./PreviewPanel.module.css";

interface PreviewPanelProps {
  bullets: string[];
  previewStatus: "idle" | "ready";
  generateStatus: string;
  generateError: string;
  interviewQuestions: InterviewQuestionItem[];
  interviewStatus: string;
  interviewError: string;
  interviewLoading: boolean;
  selectedQuestion: string;
  interviewFollowUps: InterviewFollowUpItem[];
  onGenerateInterviewQuestions: () => Promise<void>;
  onGenerateFollowUps: (question: string) => Promise<void>;
}

export function PreviewPanel({
  bullets,
  previewStatus,
  generateStatus,
  generateError,
  interviewQuestions,
  interviewStatus,
  interviewError,
  interviewLoading,
  selectedQuestion,
  interviewFollowUps,
  onGenerateInterviewQuestions,
  onGenerateFollowUps
}: PreviewPanelProps) {
  return (
    <section className={styles.panel}>
      <div className={styles.panelHeader}>
        <div>
          <p className={styles.panelLabel}>实时预览</p>
          <h2 className={styles.panelTitle}>右侧预览会跟随输入持续更新</h2>
        </div>
        <p className={styles.panelMeta}>先生成项目描述，再继续展开技术面试模拟。整个结果区会保持在同一工作流里。</p>
      </div>

      {previewStatus === "ready" ? (
        <div className={styles.previewStack}>
          <div className={styles.previewCard}>
            <div className={styles.cardHeader}>
              <div>
                <p className={styles.previewLabel}>项目描述预览</p>
                <h3 className={styles.cardTitle}>适合直接放进简历的项目经历表达</h3>
              </div>
              {generateStatus ? <span className={styles.statusChip}>{generateStatus}</span> : null}
            </div>

            {generateError ? <p className={styles.errorText}>{generateError}</p> : null}

            <ul className={styles.bulletList}>
              {bullets.map((bullet) => (
                <li key={bullet}>{bullet}</li>
              ))}
            </ul>
          </div>

          <div className={styles.previewCard}>
            <div className={styles.interviewHeader}>
              <div>
                <p className={styles.previewLabel}>技术面试模拟</p>
                <h3 className={styles.cardTitle}>围绕当前项目继续深挖技术问答</h3>
                <p className={styles.interviewHint}>先出一轮题库，再按单题继续追问，便于你边改简历边练表达。</p>
              </div>
              <button className={styles.interviewButton} type="button" disabled={interviewLoading} onClick={() => void onGenerateInterviewQuestions()}>
                {interviewLoading ? "生成中..." : "生成技术面试题"}
              </button>
            </div>

            {interviewStatus ? <p className={styles.statusLine}>{interviewStatus}</p> : null}
            {interviewError ? <p className={styles.errorText}>{interviewError}</p> : null}

            {interviewQuestions.length > 0 ? (
              <div className={styles.questionList}>
                {interviewQuestions.map((item) => (
                  <article className={styles.questionCard} key={item.id}>
                    <div className={styles.questionTop}>
                      <h4 className={styles.questionTitle}>{item.question}</h4>
                      <span className={styles.intentChip}>{item.intent}</span>
                    </div>
                    <p className={styles.questionGuide}>{item.answerGuide}</p>
                    <button
                      className={styles.followUpButton}
                      type="button"
                      disabled={interviewLoading}
                      onClick={() => void onGenerateFollowUps(item.question)}
                    >
                      继续深挖
                    </button>
                  </article>
                ))}
              </div>
            ) : (
              <p className={styles.interviewHint}>生成后，这里会出现一组围绕当前项目的技术面试题。</p>
            )}

            {selectedQuestion ? (
              <div className={styles.followUpPanel}>
                <p className={styles.previewLabel}>追问展开</p>
                <h4 className={styles.questionTitle}>{selectedQuestion}</h4>
                <div className={styles.followUpList}>
                  {interviewFollowUps.map((item) => (
                    <article className={styles.followUpCard} key={item.question}>
                      <h5 className={styles.followUpTitle}>{item.question}</h5>
                      <p className={styles.questionMeta}>{item.intent}</p>
                      <p className={styles.questionGuide}>{item.answerGuide}</p>
                    </article>
                  ))}
                </div>
              </div>
            ) : null}
          </div>
        </div>
      ) : (
        <EmptyPreviewState />
      )}
    </section>
  );
}
