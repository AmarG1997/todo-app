import { render, screen } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { getActivity, getSummary } from "../api/summaryApi.js";
import App from "../components/App.jsx";
import SummaryPage from "./SummaryPage.jsx";

vi.mock("../api/summaryApi.js");

const summary = {
  byStatus: { OPEN: 2, DONE: 1, OVERDUE: 4 },
  byPriority: { LOW: 0, MEDIUM: 5, HIGH: 3 },
};
const emptySummary = {
  byStatus: { OPEN: 0, DONE: 0, OVERDUE: 0 },
  byPriority: { LOW: 0, MEDIUM: 0, HIGH: 0 },
};
const deletedMilk = {
  type: "DELETED",
  taskTitle: "Milk",
  happenedAt: "2027-01-10T08:00:00Z",
};

describe("SummaryPage", () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it("shows the totals, the priorities and the recent activity", async () => {
    getSummary.mockResolvedValue(summary);
    getActivity.mockResolvedValue([deletedMilk]);
    render(<SummaryPage />);

    expect((await screen.findByTestId("count-open")).textContent).toBe("Open2");
    expect(screen.getByTestId("count-overdue").textContent).toBe("Overdue4");
    expect(screen.getByTestId("count-medium").textContent).toBe("Medium5");
    const activityText = screen.getByTestId("activity-list").textContent;
    expect(activityText).toContain("Deleted Milk");
    expect(activityText).toContain("10 Jan 2027");
  });

  it("is the page at the address /summary", async () => {
    window.history.pushState({}, "", "/summary");
    getSummary.mockResolvedValue(summary);
    getActivity.mockResolvedValue([]);
    render(<App />);

    expect(await screen.findByTestId("count-open")).toBeTruthy();
  });

  it("says when both parts are loading", () => {
    getSummary.mockReturnValue(new Promise(() => {}));
    getActivity.mockReturnValue(new Promise(() => {}));
    render(<SummaryPage />);

    expect(screen.getAllByText("Loading...")).toHaveLength(2);
  });

  it("says when there is nothing yet", async () => {
    getSummary.mockResolvedValue(emptySummary);
    getActivity.mockResolvedValue([]);
    render(<SummaryPage />);

    expect(await screen.findByText("No tasks yet.")).toBeTruthy();
    expect(await screen.findByText("Nothing has happened yet.")).toBeTruthy();
  });

  it("still shows the totals when the activity cannot be loaded", async () => {
    getSummary.mockResolvedValue(summary);
    getActivity.mockRejectedValue(new Error("Something went wrong"));
    render(<SummaryPage />);

    expect((await screen.findByRole("alert")).textContent).toBe(
      "Something went wrong",
    );
    expect(await screen.findByTestId("count-open")).toBeTruthy();
  });
});
