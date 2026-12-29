import { STATUS_LABELS } from "../utils/labels.js";
import BoardColumn from "./BoardColumn.jsx";

/** The board with one column for each status, or only the column you chose. */
const TaskBoard = ({ tasks, chosenStatus, onMove, onEdit, onDelete }) => {
  const statuses = chosenStatus ? [chosenStatus] : Object.keys(STATUS_LABELS);

  const handleDrop = (taskId, status) => {
    const task = tasks.find(({ id }) => String(id) === taskId);
    if (task) {
      onMove(task, status);
    }
  };

  return (
    <div className="board">
      {statuses.map((status) => (
        <BoardColumn
          key={status}
          status={status}
          tasks={tasks.filter((task) => task.status === status)}
          onDrop={handleDrop}
          onMove={onMove}
          onEdit={onEdit}
          onDelete={onDelete}
        />
      ))}
    </div>
  );
};

export default TaskBoard;
