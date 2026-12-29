import { describe, expect, it } from "vitest";
import { filterTasks, NO_FILTER } from "./filterTasks.js";

const openLow = { id: 1, status: "OPEN", priority: "LOW" };
const openHigh = { id: 2, status: "OPEN", priority: "HIGH" };
const doneHigh = { id: 3, status: "DONE", priority: "HIGH" };
const tasks = [openLow, openHigh, doneHigh];

describe("filterTasks", () => {
  it("keeps every task without a filter", () => {
    expect(filterTasks(tasks, NO_FILTER)).toEqual(tasks);
  });

  it("filters by status only", () => {
    const filter = { status: "OPEN", priority: "" };
    expect(filterTasks(tasks, filter)).toEqual([openLow, openHigh]);
  });

  it("filters by priority only", () => {
    const filter = { status: "", priority: "HIGH" };
    expect(filterTasks(tasks, filter)).toEqual([openHigh, doneHigh]);
  });

  it("filters by status and priority together", () => {
    const filter = { status: "OPEN", priority: "HIGH" };
    expect(filterTasks(tasks, filter)).toEqual([openHigh]);
  });

  it("returns an empty list when nothing fits", () => {
    const filter = { status: "OVERDUE", priority: "" };
    expect(filterTasks(tasks, filter)).toEqual([]);
  });
});
