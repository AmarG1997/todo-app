import { PRIORITY_LABELS, STATUS_LABELS } from "../utils/labels.js";
import LabelOptions from "./LabelOptions.jsx";

/** The two menus that choose which tasks are shown. */
const TaskFilter = ({ filter, onChange }) => {
  const handleChange = ({ target }) =>
    onChange({ ...filter, [target.name]: target.value });

  return (
    <div className="task-filter">
      <label>
        Show status
        <select
          name="status"
          value={filter.status}
          onChange={handleChange}
          data-testid="task-filter-status"
        >
          <option value="">All</option>
          <LabelOptions labels={STATUS_LABELS} />
        </select>
      </label>
      <label>
        Show priority
        <select
          name="priority"
          value={filter.priority}
          onChange={handleChange}
          data-testid="task-filter-priority"
        >
          <option value="">All</option>
          <LabelOptions labels={PRIORITY_LABELS} />
        </select>
      </label>
    </div>
  );
};

export default TaskFilter;
