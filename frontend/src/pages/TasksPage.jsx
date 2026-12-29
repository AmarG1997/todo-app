import { useState } from "react";
import { changeTask, deleteTask, getTasks } from "../api/taskApi.js";
import LoadStatus from "../components/LoadStatus.jsx";
import TaskBoard from "../components/TaskBoard.jsx";
import TaskDialog from "../components/TaskDialog.jsx";
import TaskFilter from "../components/TaskFilter.jsx";
import { useServerData } from "../hooks/useServerData.js";
import { filterTasks, NO_FILTER } from "../utils/filterTasks.js";
import { findNewStatus } from "../utils/moveTask.js";

const findEmptyMessage = (tasks, shownTasks) => {
  if (tasks.length === 0) {
    return "No tasks yet. Add your first one with the Create button.";
  }
  return shownTasks.length === 0 ? "No task fits this filter." : "";
};

/** The page with the board, to move, change, delete and filter tasks. */
const TasksPage = ({ createdCount }) => {
  const { data, errorMessage, isLoading, reload } = useServerData(
    getTasks,
    createdCount,
  );
  const [filter, setFilter] = useState(NO_FILTER);
  const [editedTask, setEditedTask] = useState(null);
  const [actionError, setActionError] = useState("");
  const tasks = data ?? [];
  const shownTasks = filterTasks(tasks, filter);

  const runAction = async (action) => {
    setActionError("");
    try {
      await action();
      await reload();
    } catch (error) {
      setActionError(error.message);
    }
  };

  const handleMove = (task, columnStatus) => {
    const status = findNewStatus(task, columnStatus);
    if (status) {
      const { id, title, dueDate, priority } = task;
      runAction(() => changeTask(id, { title, dueDate, priority, status }));
    }
  };

  const handleSave = async (values) => {
    await changeTask(editedTask.id, values);
    setEditedTask(null);
    await reload();
  };

  return (
    <>
      <TaskFilter filter={filter} onChange={setFilter} />
      <LoadStatus
        isLoading={isLoading}
        errorMessage={errorMessage}
        emptyMessage={findEmptyMessage(tasks, shownTasks)}
      />
      {actionError && (
        <p className="error action-error" role="alert">
          {actionError}
        </p>
      )}
      {data && (
        <TaskBoard
          tasks={shownTasks}
          chosenStatus={filter.status}
          onMove={handleMove}
          onEdit={setEditedTask}
          onDelete={({ id }) => runAction(() => deleteTask(id))}
        />
      )}
      {editedTask && (
        <TaskDialog
          task={editedTask}
          onSave={handleSave}
          onClose={() => setEditedTask(null)}
        />
      )}
    </>
  );
};

export default TasksPage;
