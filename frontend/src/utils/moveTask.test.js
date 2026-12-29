import { describe, expect, it } from "vitest";
import { findNewStatus } from "./moveTask.js";

describe("findNewStatus", () => {
  it("finishes a task that moves to Done", () => {
    expect(findNewStatus({ status: "OPEN" }, "DONE")).toBe("DONE");
    expect(findNewStatus({ status: "OVERDUE" }, "DONE")).toBe("DONE");
  });

  it("opens a done task again, and lets the server choose Overdue", () => {
    expect(findNewStatus({ status: "DONE" }, "OPEN")).toBe("OPEN");
    expect(findNewStatus({ status: "DONE" }, "OVERDUE")).toBe("OPEN");
  });

  it("changes nothing in the same column or between Open and Overdue", () => {
    expect(findNewStatus({ status: "DONE" }, "DONE")).toBeNull();
    expect(findNewStatus({ status: "OPEN" }, "OVERDUE")).toBeNull();
    expect(findNewStatus({ status: "OVERDUE" }, "OPEN")).toBeNull();
  });
});
