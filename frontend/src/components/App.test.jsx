import { fireEvent, render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { getActivity, getSummary } from "../api/summaryApi.js";
import { addTask, getTasks } from "../api/taskApi.js";
import App from "./App.jsx";

vi.mock("../api/taskApi.js");
vi.mock("../api/summaryApi.js");

const milk = {
  id: 1,
  title: "Milk",
  dueDate: "2027-01-10",
  priority: "MEDIUM",
  status: "OPEN",
};
const summary = {
  byStatus: { OPEN: 0, DONE: 0, OVERDUE: 0 },
  byPriority: { LOW: 0, MEDIUM: 0, HIGH: 0 },
};

const createMilk = async () => {
  await userEvent.click(screen.getByTestId("create-button"));
  await userEvent.type(screen.getByLabelText("Title"), "Milk");
  fireEvent.change(screen.getByLabelText("Due date"), {
    target: { value: "2027-01-10" },
  });
  await userEvent.click(screen.getByTestId("task-form-save"));
};

describe("App", () => {
  beforeEach(() => {
    vi.resetAllMocks();
    window.history.pushState({}, "", "/");
  });

  it("shows a new task after adding it, and the next form is empty", async () => {
    getTasks.mockResolvedValueOnce([]).mockResolvedValueOnce([milk]);
    addTask.mockResolvedValue(milk);
    render(<App />);
    await screen.findByText(/No tasks yet/);

    await createMilk();

    expect(await screen.findByText("Milk")).toBeTruthy();
    expect(screen.queryByTestId("task-dialog")).toBeNull();
    await userEvent.click(screen.getByTestId("create-button"));
    expect(screen.getByLabelText("Title").value).toBe("");
  });

  it("keeps the window open with the message when adding fails", async () => {
    getTasks.mockResolvedValue([]);
    addTask.mockRejectedValue(new Error("Title is wrong."));
    render(<App />);

    await createMilk();

    expect((await screen.findByRole("alert")).textContent).toBe(
      "Title is wrong.",
    );
    expect(screen.getByLabelText("Title").value).toBe("Milk");
  });

  it("closes the window with Cancel, without adding a task", async () => {
    getTasks.mockResolvedValue([]);
    render(<App />);

    await userEvent.click(screen.getByTestId("create-button"));
    await userEvent.click(screen.getByRole("button", { name: "Cancel" }));

    expect(screen.queryByTestId("task-dialog")).toBeNull();
    expect(addTask).not.toHaveBeenCalled();
  });

  it("loads the summary again after adding a task there", async () => {
    window.history.pushState({}, "", "/summary");
    getActivity.mockResolvedValue([]);
    getSummary.mockResolvedValueOnce(summary).mockResolvedValueOnce({
      ...summary,
      byStatus: { ...summary.byStatus, OPEN: 1 },
    });
    addTask.mockResolvedValue(milk);
    render(<App />);
    await screen.findByText("Open");

    await createMilk();

    await vi.waitFor(() =>
      expect(screen.getByTestId("count-open").textContent).toBe("Open1"),
    );
  });
});
