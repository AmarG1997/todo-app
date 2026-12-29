import { formatDay, formatTaskKey, PRIORITY_LABELS } from "../utils/labels.js";
import { TASK_DRAG_TYPE } from "../utils/moveTask.js";

/** One task on the board, with its tick box and its buttons. */
const TaskCard = ({ task, onMove, onEdit, onDelete }) => {
  const handleDragStart = ({ dataTransfer }) => {
    dataTransfer.setData(TASK_DRAG_TYPE, String(task.id));
    dataTransfer.effectAllowed = "move";
  };

  const handleTick = ({ target }) =>
    onMove(task, target.checked ? "DONE" : "OPEN");

  const handleDelete = () => {
    if (window.confirm(`Delete "${task.title}"?`)) {
      onDelete(task);
    }
  };

  return (
    <article
      className="task-card"
      draggable
      onDragStart={handleDragStart}
      data-testid="task-card"
    >
      <label className="task-title">
        <input
          type="checkbox"
          checked={task.status === "DONE"}
          onChange={handleTick}
          data-testid="task-card-done"
        />
        {task.title}
      </label>
      <p className="due-date">Due {formatDay(task.dueDate)}</p>
      <footer>
        <span className={`badge priority-${task.priority.toLowerCase()}`}>
          {PRIORITY_LABELS[task.priority]}
        </span>
        <span className="quiet">{formatTaskKey(task.id)}</span>
        <button
          type="button"
          onClick={() => onEdit(task)}
          aria-label={`Edit ${task.title}`}
          data-testid="task-card-edit"
        >
          Edit
        </button>
        <button
          type="button"
          onClick={handleDelete}
          aria-label={`Delete ${task.title}`}
          data-testid="task-card-delete"
        >
          Delete
        </button>
      </footer>
    </article>
  );
};

export default TaskCard;
