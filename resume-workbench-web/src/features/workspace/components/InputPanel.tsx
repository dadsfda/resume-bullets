import type { InputMode } from "../types";
import { ModeTabs } from "./ModeTabs";
import styles from "./InputPanel.module.css";

interface InputPanelProps {
  mode: InputMode;
  readmeText: string;
  resumeText: string;
  onModeChange: (mode: InputMode) => void;
  onReadmeTextChange: (value: string) => void;
  onResumeTextChange: (value: string) => void;
  onGenerateBullets: () => Promise<void>;
  onExtractProjects: () => Promise<void>;
}

export function InputPanel({
  mode,
  readmeText,
  resumeText,
  onModeChange,
  onReadmeTextChange,
  onResumeTextChange,
  onGenerateBullets,
  onExtractProjects
}: InputPanelProps) {
  return (
    <section className={styles.panel}>
      <div className={styles.panelHeader}>
        <p className={styles.panelLabel}>输入工作台</p>
        <ModeTabs mode={mode} onModeChange={onModeChange} />
      </div>

      <div className={styles.card}>
        <h2 className={styles.cardTitle}>{mode === "readme" ? "项目文档输入" : "简历提取入口"}</h2>
        <p className={styles.cardHint}>
          {mode === "readme"
            ? "上传 README 或直接粘贴项目文档，再补充岗位上下文。"
            : "上传简历或粘贴简历文本，先提取项目经历，再进入优化流程。"}
        </p>

        {mode === "readme" ? (
          <div className={styles.editorBlock}>
            <label className={styles.fieldLabel} htmlFor="readme-text">
              项目文档文本
            </label>
            <textarea
              id="readme-text"
              className={styles.textarea}
              value={readmeText}
              onChange={(event) => onReadmeTextChange(event.target.value)}
              placeholder="粘贴 README 或项目文档内容。"
            />
            <button className={styles.actionButton} type="button" onClick={() => void onGenerateBullets()}>
              生成项目描述
            </button>
          </div>
        ) : (
          <div className={styles.editorBlock}>
            <label className={styles.fieldLabel} htmlFor="resume-text">
              简历文本
            </label>
            <textarea
              id="resume-text"
              className={styles.textarea}
              value={resumeText}
              onChange={(event) => onResumeTextChange(event.target.value)}
              placeholder="粘贴完整简历文本，系统会先提取项目经历。"
            />
            <button className={styles.actionButton} type="button" onClick={() => void onExtractProjects()}>
              提取项目经历
            </button>
            <label className={styles.fieldLabel} htmlFor="extracted-project-text">
              提取后的项目文档
            </label>
            <textarea
              id="extracted-project-text"
              className={styles.textarea}
              value={readmeText}
              onChange={(event) => onReadmeTextChange(event.target.value)}
              placeholder="提取结果会回填到这里，确认后可继续用于优化。"
            />
            <button className={styles.secondaryButton} type="button" onClick={() => void onGenerateBullets()}>
              将提取结果用于优化
            </button>
          </div>
        )}
      </div>

      <div className={styles.card}>
        <h3 className={styles.cardSubtitle}>岗位与补充信息</h3>
        <p className={styles.cardHint}>下一步会在这里接岗位选择、追问表单和结果细化操作。</p>
      </div>
    </section>
  );
}
