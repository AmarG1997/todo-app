import { EVENT_LABELS, formatMoment } from "../utils/labels.js";

/** The latest events, newest first. */
const ActivityList = ({ events }) => (
  <ul className="activity-list" data-testid="activity-list">
    {events.map((event, index) => (
      // Events have no id, and their rows hold no state, so the position is enough.
      <li key={index}>
        <strong className={`badge event-${event.type.toLowerCase()}`}>
          {EVENT_LABELS[event.type]}
        </strong>{" "}
        <span className="activity-title">{event.taskTitle}</span>{" "}
        <time className="quiet" dateTime={event.happenedAt}>
          {formatMoment(event.happenedAt)}
        </time>
      </li>
    ))}
  </ul>
);

export default ActivityList;
