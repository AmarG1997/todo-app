import { useState } from "react";
import { addTask } from "../api/taskApi.js";
import SummaryPage from "../pages/SummaryPage.jsx";
import TasksPage from "../pages/TasksPage.jsx";
import SideMenu from "./SideMenu.jsx";
import TaskDialog from "./TaskDialog.jsx";

const SUMMARY_PATH = "/summary";

/** The frame around both pages: the top bar, the menu and the window for a new task. */
const App = () => {
  const [isCreating, setIsCreating] = useState(false);
  const [createdCount, setCreatedCount] = useState(0);
  const isSummary = window.location.pathname === SUMMARY_PATH;
  const Page = isSummary ? SummaryPage : TasksPage;

  const handleCreate = async (task) => {
    await addTask(task);
    setIsCreating(false);
    // The new number tells the page to load its data again.
    setCreatedCount((count) => count + 1);
  };

  return (
    <div className="app">
      <header className="top-bar">
        <span className="app-name">To-Do</span>
        <button
          type="button"
          className="primary"
          onClick={() => setIsCreating(true)}
          data-testid="create-button"
        >
          + Create
        </button>
      </header>
      <SideMenu summaryPath={SUMMARY_PATH} isSummary={isSummary} />
      <main>
        <h1>{isSummary ? "Summary" : "Board"}</h1>
        <Page createdCount={createdCount} />
      </main>
      {isCreating && (
        <TaskDialog
          onSave={handleCreate}
          onClose={() => setIsCreating(false)}
        />
      )}
    </div>
  );
};

export default App;
