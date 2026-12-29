import { useState } from "react";
import { TASK_DRAG_TYPE } from "../utils/moveTask.js";
import { STATUS_LABELS } from "../utils/labels.js";
import TaskCard from "./TaskCard.jsx";

/** One column of the board. You can drop a card on it. */
const BoardColumn = ({ status, tasks, onDrop, onMove, onEdit, onDelete }) => {
  const [isTarget, setIsTarget] = useState(false);

  const allowTaskDrop = (event) => {
    if (event.dataTransfer.types.includes(TASK_DRAG_TYPE)) {
      // Without this on both events, the browser can refuse a quick drop.
      event.preventDefault();
      setIsTarget(true);
    }
  };

  const handleDragLeave = ({ currentTarget, relatedTarget }) => {
    // Moving over a card inside the column also counts as leaving it.
    if (!currentTarget.contains(relatedTarget)) {
      setIsTarget(false);
    }
  };

  const handleDrop = (event) => {
    event.preventDefault();
    setIsTarget(false);
    onDrop(event.dataTransfer.getData(TASK_DRAG_TYPE), status);
  };

  return (
    <section
      className={`column column-${status.toLowerCase()}${isTarget ? " drop-target" : ""}`}
      aria-label={STATUS_LABELS[status]}
      onDragEnter={allowTaskDrop}
      onDragOver={allowTaskDrop}
      onDragLeave={handleDragLeave}
      onDrop={handleDrop}
      data-testid={`column-${status.toLowerCase()}`}
    >
      <h2>
        {STATUS_LABELS[status]}{" "}
        <span className="column-count">{tasks.length}</span>
      </h2>
      <ul>
        {tasks.map((task) => (
          <li key={task.id}>
            <TaskCard
              task={task}
              onMove={onMove}
              onEdit={onEdit}
              onDelete={onDelete}
            />
          </li>
        ))}
      </ul>
    </section>
  );
};

export default BoardColumn;
