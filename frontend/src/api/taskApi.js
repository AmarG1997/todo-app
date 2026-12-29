import { request } from "./request.js";

const TASKS_PATH = "/api/tasks";

export const getTasks = () => request(TASKS_PATH);

export const addTask = (task) => request(TASKS_PATH, "POST", task);

export const changeTask = (id, task) =>
  request(`${TASKS_PATH}/${id}`, "PUT", task);

export const deleteTask = (id) => request(`${TASKS_PATH}/${id}`, "DELETE");
