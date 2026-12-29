import { STATUS_LABELS } from "../utils/labels.js";

/** One coloured tile for each status, with its number of tasks. */
const CountList = ({ counts }) => (
  <dl className="count-list">
    {Object.entries(STATUS_LABELS).map(([status, label]) => (
      <div
        key={status}
        className={`tile tile-${status.toLowerCase()}`}
        data-testid={`count-${status.toLowerCase()}`}
      >
        <dt>{label}</dt>
        <dd>{counts[status]}</dd>
      </div>
    ))}
  </dl>
);

export default CountList;
