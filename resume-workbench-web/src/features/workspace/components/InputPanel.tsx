import type { AnswerField, InputMode } from "../types";
import type { FollowupAnswers, TargetRole } from "../../../api/resume";
import { ModeTabs } from "./ModeTabs";
import styles from "./InputPanel.module.css";

interface InputPanelProps {
  mode: InputMode;
  targetRole: TargetRole;
  answers: FollowupAnswers;
  readmeText: string;
  resumeText: string;
  readmeFileName: string;
  resumeFileName: string;
  generateStatus: string;
  generateError: string;
  generating: boolean;
  extractStatus: string;
  extractError: string;
  extracting: boolean;
  onModeChange: (mode: InputMode) => void;
  onTargetRoleChange: (role: TargetRole) => void;
  onAnswerChange: (field: AnswerField, value: string) => void;
  onReadmeTextChange: (value: string) => void;
  onResumeTextChange: (value: string) => void;
  onReadmeFileSelect: (file: File | null) => Promise<void>;
  onResumeFileSelect: (file: File | null) => void;
  onGenerateBullets: () => Promise<void>;
  onExtractProjects: () => Promise<void>;
}

const ROLE_OPTIONS: Array<{ value: TargetRole; label: string; hint: string }> = [
  { value: "FRONTEND", label: "前端", hint: "强调交互、状态和性能" },
  { value: "BACKEND", label: "后端", hint: "强调接口、数据和稳定性" },
  { value: "FULLSTACK", label: "全栈", hint: "强调端到端负责能力" },
  { value: "AI_APPLICATION", label: "AI 应用", hint: "强调模型接入与效果落地" }
];

const FOLLOW_UP_FIELDS: Array<{ key: AnswerField; label: string; placeholder: string }> = [
  {
    key: "ownership",
    label: "你在项目中具体负责了什么？",
    placeholder: "比如负责哪些模块、接口、页面或部署环节"
  },
  {
    key: "problem",
    label: "这个项目主要解决什么问题？",
    placeholder: "尽量写清典型用户和真实使用场景"
  },
  {
    key: "decisions",
    label: "你做过哪些关键技术决策或难点攻克？",
    placeholder: "比如架构拆分、缓存策略、性能优化、模型接入"
  },
  {
    key: "outcomes",
    label: "这个项目最终有什么结果或效果？",
    placeholder: "优先填写量化结果，没有数据也可以写上线、反馈或完成度"
  },
  {
    key: "extras",
    label: "补充信息（可选）",
    placeholder: "比如技术栈、协作方式、上线地址、比赛成绩"
  }
];

export function InputPanel({
  mode,
  targetRole,
  answers,
  readmeText,
  resumeText,
  readmeFileName,
  resumeFileName,
  generateStatus,
  generateError,
  generating,
  extractStatus,
  extractError,
  extracting,
  onModeChange,
  onTargetRoleChange,
  onAnswerChange,
  onReadmeTextChange,
  onResumeTextChange,
  onReadmeFileSelect,
  onResumeFileSelect,
  onGenerateBullets,
  onExtractProjects
}: InputPanelProps) {
  return (
    <section className={styles.panel}>
      <div className={styles.panelHeader}>
        <div>
          <p className={styles.panelLabel}>输入工作台</p>
          <h2 className={styles.panelTitle}>准备材料并补齐上下文</h2>
        </div>
        <ModeTabs mode={mode} onModeChange={onModeChange} />
      </div>

      <div className={styles.card}>
        <div className={styles.cardIntro}>
          <div>
            <h3 className={styles.cardTitle}>{mode === "readme" ? "项目文档输入" : "简历提取入口"}</h3>
            <p className={styles.cardHint}>
              {mode === "readme"
                ? "上传 README 或直接粘贴项目文档，再补充岗位上下文。"
                : "上传简历或粘贴简历文本，先提取项目经历，再进入优化流程。"}
            </p>
          </div>
          <span className={styles.modeBadge}>{mode === "readme" ? "项目模式" : "简历模式"}</span>
        </div>

        {mode === "readme" ? (
          <div className={styles.editorBlock}>
            <div className={styles.uploadRow}>
              <label className={styles.uploadButton} htmlFor="readme-file">
                上传 README / 项目文档
              </label>
              <input
                id="readme-file"
                className={styles.hiddenInput}
                type="file"
                accept=".md,.markdown,.txt"
                aria-label="上传 README / 项目文档"
                onChange={(event) => void onReadmeFileSelect(event.target.files?.[0] ?? null)}
              />
              <span className={styles.uploadMeta}>
                {readmeFileName ? `已载入：${readmeFileName}` : "支持 Markdown / TXT"}
              </span>
            </div>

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

            <div className={styles.actionRow}>
              <button className={styles.actionButton} type="button" disabled={generating} onClick={() => void onGenerateBullets()}>
                {generating ? "生成中..." : "生成项目描述"}
              </button>
              {generateStatus ? <span className={styles.statusText}>{generateStatus}</span> : null}
            </div>
            {generateError ? <p className={styles.errorText}>{generateError}</p> : null}
          </div>
        ) : (
          <div className={styles.editorBlock}>
            <div className={styles.uploadRow}>
              <label className={styles.uploadButton} htmlFor="resume-file">
                上传 Word 简历
              </label>
              <input
                id="resume-file"
                className={styles.hiddenInput}
                type="file"
                accept=".docx,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                aria-label="上传 Word 简历"
                onChange={(event) => onResumeFileSelect(event.target.files?.[0] ?? null)}
              />
              <span className={styles.uploadMeta}>
                {resumeFileName ? `已载入：${resumeFileName}` : "支持 .docx 文件"}
              </span>
            </div>

            <label className={styles.fieldLabel} htmlFor="resume-text">
              简历文本
            </label>
            <textarea
              id="resume-text"
              className={styles.textarea}
              value={resumeText}
              onChange={(event) => onResumeTextChange(event.target.value)}
              placeholder="也可以直接粘贴完整简历文本，系统会先提取项目经历。"
            />

            <div className={styles.actionRow}>
              <button className={styles.actionButton} type="button" disabled={extracting} onClick={() => void onExtractProjects()}>
                {extracting ? "提取中..." : "提取项目经历"}
              </button>
              {extractStatus ? <span className={styles.statusText}>{extractStatus}</span> : null}
            </div>
            {extractError ? <p className={styles.errorText}>{extractError}</p> : null}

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
            <button className={styles.secondaryButton} type="button" disabled={generating} onClick={() => void onGenerateBullets()}>
              {generating ? "生成中..." : "将提取结果用于优化"}
            </button>
          </div>
        )}
      </div>

      <div className={styles.card}>
        <div className={styles.cardIntro}>
          <div>
            <h3 className={styles.cardSubtitle}>岗位与追问表单</h3>
            <p className={styles.cardHint}>先把目标岗位和项目细节补齐，生成结果会更像真实简历表达。</p>
          </div>
        </div>

        <div className={styles.roleField}>
          <label className={styles.fieldLabel} htmlFor="target-role">
            目标岗位
          </label>
          <select
            id="target-role"
            className={styles.select}
            aria-label="目标岗位"
            value={targetRole}
            onChange={(event) => onTargetRoleChange(event.target.value as TargetRole)}
          >
            {ROLE_OPTIONS.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label} · {option.hint}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.followupGrid}>
          {FOLLOW_UP_FIELDS.map((field) => (
            <div className={styles.followupItem} key={field.key}>
              <label className={styles.fieldLabel} htmlFor={`answer-${field.key}`}>
                {field.label}
              </label>
              <textarea
                id={`answer-${field.key}`}
                className={styles.textareaSmall}
                value={answers[field.key]}
                placeholder={field.placeholder}
                onChange={(event) => onAnswerChange(field.key, event.target.value)}
              />
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
