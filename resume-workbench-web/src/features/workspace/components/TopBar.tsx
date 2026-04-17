import styles from "./TopBar.module.css";

export function TopBar() {
  return (
    <header className={styles.topBar}>
      <div>
        <p className={styles.eyebrow}>Resume Workbench</p>
        <h1 className={styles.title}>项目经历优化台</h1>
      </div>
      <p className={styles.subtitle}>把项目经历整理成更适合投递的表达</p>
    </header>
  );
}
