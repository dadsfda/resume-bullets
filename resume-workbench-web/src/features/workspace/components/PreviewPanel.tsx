import type { InterviewFollowUpItem, InterviewQuestionItem } from "../../../api/interview";
import { EmptyPreviewState } from "./EmptyPreviewState";
import styles from "./PreviewPanel.module.css";

interface PreviewPanelProps {
  bullets: string[];
  previewStatus: "idle" | "ready";
  interviewQuestions: InterviewQuestionItem[];
  selectedQuestion: string;
  interviewFollowUps: InterviewFollowUpItem[];
  onGenerateInterviewQuestions: () => Promise<void>;
  onGenerateFollowUps: (question: string) => Promise<void>;
}

export function PreviewPanel({
  bullets,
  previewStatus,
  interviewQuestions,
  selectedQuestion,
  interviewFollowUps,
  onGenerateInterviewQuestions,
  onGenerateFollowUps
}: PreviewPanelProps) {
  return (
    <section className={styles.panel}>
      <div className={styles.panelHeader}>
        <p className={styles.panelLabel}>实时预览</p>
        <p className={styles.panelMeta}>结果会在这里持续展开，后面会接项目描述与技术面试模拟。</p>
      </div>
      {previewStatus === "ready" ? (
        <div className={styles.previewStack}>
          <div className={styles.previewCard}>
            <p className={styles.previewLabel}>项目描述预览</p>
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
                <p className={styles.interviewHint}>基于当前项目描述继续生成技术追问。</p>
              </div>
              <button className={styles.interviewButton} type="button" onClick={() => void onGenerateInterviewQuestions()}>
                生成技术面试题
              </button>
            </div>

            {interviewQuestions.length > 0 ? (
              <div className={styles.questionList}>
                {interviewQuestions.map((item) => (
                  <article className={styles.questionCard} key={item.id}>
                    <h3 className={styles.questionTitle}>{item.question}</h3>
                    <p className={styles.questionMeta}>{item.intent}</p>
                    <p className={styles.questionGuide}>{item.answerGuide}</p>
                    <button
                      className={styles.followUpButton}
                      type="button"
                      onClick={() => void onGenerateFollowUps(item.question)}
                    >
                      继续深挖
                    </button>
                  </article>
                ))}
              </div>
            ) : (
              <p className={styles.interviewHint}>生成后，这里会出现 8 道贴合项目的技术面试题。</p>
            )}

            {selectedQuestion ? (
              <div className={styles.followUpPanel}>
                <p className={styles.previewLabel}>追问展开</p>
                <h3 className={styles.questionTitle}>{selectedQuestion}</h3>
                <div className={styles.followUpList}>
                  {interviewFollowUps.map((item) => (
                    <article className={styles.followUpCard} key={item.question}>
                      <h4>{item.question}</h4>
                      <p>{item.intent}</p>
                      <p>{item.answerGuide}</p>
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
