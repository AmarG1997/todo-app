/** Marks a dragged card, so that a column ignores other things you drag over it. */
export const TASK_DRAG_TYPE = "application/x-todo-task";

/**
 * The status to send when a task moves to a column, or null when nothing changes.
 * The server chooses between Open and Overdue, so both columns mean "not done".
 */
export const findNewStatus = (task, columnStatus) => {
  const willBeDone = columnStatus === "DONE";
  if (willBeDone === (task.status === "DONE")) {
    return null;
  }
  return willBeDone ? "DONE" : "OPEN";
};
