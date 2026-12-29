export const STATUS_LABELS = {
  OPEN: "Open",
  OVERDUE: "Overdue",
  DONE: "Done",
};

export const PRIORITY_LABELS = {
  LOW: "Low",
  MEDIUM: "Medium",
  HIGH: "High",
};

export const EVENT_LABELS = {
  ADDED: "Added",
  EDITED: "Edited",
  DONE: "Done",
  REOPENED: "Reopened",
  DELETED: "Deleted",
  OVERDUE: "Overdue",
};

const DAY_FORMAT = new Intl.DateTimeFormat("en-GB", { dateStyle: "medium" });
const MOMENT_FORMAT = new Intl.DateTimeFormat("en-GB", {
  dateStyle: "medium",
  timeStyle: "short",
});

/** Without "T00:00", JavaScript reads the day in UTC and can show the day before. */
export const formatDay = (day) => DAY_FORMAT.format(new Date(`${day}T00:00`));

/** The short number on a card, such as TODO-7. */
export const formatTaskKey = (id) => `TODO-${id}`;

export const formatMoment = (moment) => MOMENT_FORMAT.format(new Date(moment));
