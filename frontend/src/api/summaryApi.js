import { request } from "./request.js";

export const getSummary = () => request("/api/summary");

export const getActivity = () => request("/api/activity");
