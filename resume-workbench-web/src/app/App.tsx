import styles from "./App.module.css";
import { WorkbenchPage } from "../features/workspace/WorkbenchPage";

export default function App() {
  return (
    <div className={styles.appShell}>
      <WorkbenchPage />
    </div>
  );
}
