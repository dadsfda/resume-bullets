import styles from "./TopBar.module.css";

export function TopBar() {
  return (
    <header className={styles.topBar}>
      <div className={styles.titleBlock}>
        <p className={styles.eyebrow}>Resume Workbench</p>
        <h1 className={styles.title}>项目经历优化台</h1>
        <p className={styles.lead}>把项目经历整理成更适合投递的表达</p>
      </div>

      <div className={styles.metaPanel}>
        <p className={styles.metaLabel}>当前工作流</p>
        <p className={styles.metaValue}>上传材料 → 补齐上下文 → 生成项目描述 → 技术面试模拟</p>
      </div>
    </header>
  );
}
