import { PRIORITY_LABELS } from "../utils/labels.js";

/** One bar for each priority. The longest bar is the priority with the most tasks. */
const PriorityBars = ({ counts }) => {
  const highestCount = Math.max(...Object.values(counts), 1);

  return (
    <dl className="priority-bars">
      {Object.entries(PRIORITY_LABELS).map(([priority, label]) => (
        <div key={priority} data-testid={`count-${priority.toLowerCase()}`}>
          <dt>{label}</dt>
          <dd>
            <span
              className={`bar bar-${priority.toLowerCase()}`}
              style={{ width: `${(counts[priority] / highestCount) * 100}%` }}
            />
            {counts[priority]}
          </dd>
        </div>
      ))}
    </dl>
  );
};

export default PriorityBars;
