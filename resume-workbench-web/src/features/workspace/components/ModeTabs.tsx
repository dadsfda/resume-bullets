import type { InputMode } from "../types";
import styles from "./ModeTabs.module.css";

interface ModeTabsProps {
  mode: InputMode;
  onModeChange: (mode: InputMode) => void;
}

export function ModeTabs({ mode, onModeChange }: ModeTabsProps) {
  return (
    <div className={styles.tabs} role="tablist" aria-label="输入方式">
      <button
        type="button"
        className={mode === "readme" ? styles.activeTab : styles.tab}
        onClick={() => onModeChange("readme")}
      >
        README / 项目文档
      </button>
      <button
        type="button"
        className={mode === "resume" ? styles.activeTab : styles.tab}
        onClick={() => onModeChange("resume")}
      >
        简历提取项目经历
      </button>
    </div>
  );
}
