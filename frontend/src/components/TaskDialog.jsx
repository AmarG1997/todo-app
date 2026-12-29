import { useEffect, useRef } from "react";
import { formatTaskKey } from "../utils/labels.js";
import TaskForm from "./TaskForm.jsx";

/** The window on top of the page to create a task, or to edit the given one. */
const TaskDialog = ({ task, onSave, onClose }) => {
  const dialog = useRef(null);

  // Only showModal() blocks the page behind the window and lets Escape close it.
  useEffect(() => dialog.current.showModal(), []);

  return (
    <dialog
      ref={dialog}
      className="task-dialog"
      aria-labelledby="task-dialog-title"
      onClose={onClose}
      data-testid="task-dialog"
    >
      <h2 id="task-dialog-title">
        {task ? `Edit ${formatTaskKey(task.id)}` : "Create a task"}
      </h2>
      <TaskForm task={task} onSave={onSave} onCancel={onClose} />
    </dialog>
  );
};

export default TaskDialog;
