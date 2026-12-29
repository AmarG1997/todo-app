export const NO_FILTER = { status: "", priority: "" };

/** Keeps the tasks that fit the filter. An empty value means "all". */
export const filterTasks = (tasks, { status, priority }) =>
  tasks.filter(
    (task) =>
      (status === "" || task.status === status) &&
      (priority === "" || task.priority === priority),
  );
