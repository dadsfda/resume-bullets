import styles from "./EmptyPreviewState.module.css";

export function EmptyPreviewState() {
  return (
    <div className={styles.emptyState}>
      <div className={styles.marker}>Preview</div>
      <h2 className={styles.title}>结果区会像编辑器右侧预览一样持续更新</h2>
      <p className={styles.description}>
        先在左侧选择输入方式并准备内容。生成后，这里会依次展示项目描述、细化结果和技术面试题。
      </p>
    </div>
  );
}
