import { act, fireEvent, render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { changeTask, deleteTask, getTasks } from "../api/taskApi.js";
import App from "../components/App.jsx";
import { TASK_DRAG_TYPE } from "../utils/moveTask.js";
import TasksPage from "./TasksPage.jsx";

vi.mock("../api/taskApi.js");

const milk = {
  id: 1,
  title: "Milk",
  dueDate: "2027-01-10",
  priority: "HIGH",
  status: "OPEN",
};
const bread = { ...milk, id: 2, title: "Bread", status: "DONE" };

const findColumn = (status) => within(screen.getByTestId(`column-${status}`));
const findCard = (status, title) => findColumn(status).queryByText(title);
const findHeading = (status) =>
  findColumn(status).getByRole("heading").textContent;

/** Does what the browser does when you drag a card to a column and let go. */
const dragCard = async (title, status) => {
  const values = {};
  const types = [];
  const dataTransfer = {
    setData: (type, value) => {
      values[type] = value;
      types.push(type);
    },
    getData: (type) => values[type],
    types,
  };
  const card = (await screen.findByText(title)).closest("article");
  const column = screen.getByTestId(`column-${status}`);
  fireEvent.dragStart(card, { dataTransfer });
  fireEvent.dragOver(column, { dataTransfer });
  fireEvent.drop(column, { dataTransfer });
};

describe("TasksPage", () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it("shows the tasks", async () => {
    getTasks.mockResolvedValue([milk, bread]);
    render(<TasksPage />);

    expect(await screen.findByText("Milk")).toBeTruthy();
    expect(screen.getByText("Bread")).toBeTruthy();
    expect(screen.queryByRole("status")).toBeNull();
  });

  it("says when the tasks are loading", () => {
    getTasks.mockReturnValue(new Promise(() => {}));
    render(<TasksPage />);

    expect(screen.getByRole("status").textContent).toBe("Loading...");
  });

  it("says when there are no tasks yet", async () => {
    getTasks.mockResolvedValue([]);
    render(<TasksPage />);

    expect(await screen.findByText(/No tasks yet/)).toBeTruthy();
  });

  it("shows the message when the tasks cannot be loaded", async () => {
    getTasks.mockRejectedValue(new Error("Something went wrong"));
    render(<TasksPage />);

    expect((await screen.findByRole("alert")).textContent).toBe(
      "Something went wrong",
    );
  });

  it("filters the tasks", async () => {
    getTasks.mockResolvedValue([milk, bread]);
    render(<TasksPage />);
    await screen.findByText("Milk");

    await userEvent.selectOptions(screen.getByLabelText("Show status"), "Done");
    expect(screen.queryByText("Milk")).toBeNull();
    expect(screen.getByText("Bread")).toBeTruthy();

    await userEvent.selectOptions(
      screen.getByLabelText("Show priority"),
      "Low",
    );
    expect(screen.getByText("No task fits this filter.")).toBeTruthy();
  });

  it("is the page at the address /", async () => {
    window.history.pushState({}, "", "/");
    getTasks.mockResolvedValue([milk]);
    render(<App />);

    expect(await screen.findByText("Milk")).toBeTruthy();
  });

  it("ticks a task and shows the new status", async () => {
    getTasks
      .mockResolvedValueOnce([milk])
      .mockResolvedValueOnce([{ ...milk, status: "DONE" }]);
    changeTask.mockResolvedValue();
    render(<TasksPage />);

    await userEvent.click(await screen.findByRole("checkbox"));

    expect(changeTask).toHaveBeenCalledWith(
      1,
      expect.objectContaining({ status: "DONE" }),
    );
    expect(screen.getByRole("checkbox").checked).toBe(true);
  });

  it("deletes a task and takes it off the list", async () => {
    vi.spyOn(window, "confirm").mockReturnValue(true);
    getTasks.mockResolvedValueOnce([milk]).mockResolvedValueOnce([]);
    deleteTask.mockResolvedValue(null);
    render(<TasksPage />);

    await userEvent.click(await screen.findByTestId("task-card-delete"));

    expect(deleteTask).toHaveBeenCalledWith(1);
    expect(screen.queryByText("Milk")).toBeNull();
  });

  it("opens the edit form and closes it after saving", async () => {
    getTasks.mockResolvedValue([milk]);
    changeTask.mockResolvedValue();
    render(<TasksPage />);

    await userEvent.click(await screen.findByTestId("task-card-edit"));
    await userEvent.click(screen.getByRole("button", { name: "Save" }));

    expect(changeTask).toHaveBeenCalledOnce();
    expect(screen.queryByTestId("task-edit-form")).toBeNull();
  });

  it("keeps an open edit form when its task no longer fits the filter", async () => {
    vi.useFakeTimers({ shouldAdvanceTime: true });
    getTasks
      .mockResolvedValueOnce([milk])
      .mockResolvedValue([{ ...milk, status: "OVERDUE" }]);
    render(<TasksPage />);
    fireEvent.click(await screen.findByTestId("task-card-edit"));
    fireEvent.change(screen.getByLabelText("Show status"), {
      target: { value: "OPEN" },
    });
    const editForm = within(screen.getByTestId("task-edit-form"));
    fireEvent.change(editForm.getByLabelText("Title"), {
      target: { value: "Milk and bread" },
    });

    await act(() => vi.advanceTimersByTimeAsync(60_000));

    vi.useRealTimers();
    expect(getTasks).toHaveBeenCalledTimes(2);
    expect(screen.getByDisplayValue("Milk and bread")).toBeTruthy();
  });

  it("shows a task that turned Overdue after a minute", async () => {
    vi.useFakeTimers();
    getTasks
      .mockResolvedValueOnce([milk])
      .mockResolvedValueOnce([{ ...milk, status: "OVERDUE" }]);
    render(<TasksPage />);

    await act(() => vi.advanceTimersByTimeAsync(60_000));

    vi.useRealTimers();
    expect(findCard("overdue", "Milk")).toBeTruthy();
  });

  it("puts each task in its column and shows the numbers", async () => {
    getTasks.mockResolvedValue([milk, bread]);
    render(<TasksPage />);
    await screen.findByText("Milk");

    expect(findCard("open", "Milk")).toBeTruthy();
    expect(findCard("done", "Bread")).toBeTruthy();
    expect(findHeading("open")).toBe("Open 1");
    expect(findHeading("overdue")).toBe("Overdue 0");
    expect(findHeading("done")).toBe("Done 1");
  });

  it("finishes a task when you drop its card on Done", async () => {
    getTasks
      .mockResolvedValueOnce([milk])
      .mockResolvedValueOnce([{ ...milk, status: "DONE" }]);
    changeTask.mockResolvedValue();
    render(<TasksPage />);

    await dragCard("Milk", "done");

    expect(changeTask).toHaveBeenCalledWith(1, {
      title: "Milk",
      dueDate: "2027-01-10",
      priority: "HIGH",
      status: "DONE",
    });
    await vi.waitFor(() => expect(findCard("done", "Milk")).toBeTruthy());
  });

  it("opens a done task again when you drop its card on Open", async () => {
    getTasks.mockResolvedValue([bread]);
    changeTask.mockResolvedValue();
    render(<TasksPage />);

    await dragCard("Bread", "open");

    expect(changeTask).toHaveBeenCalledWith(
      2,
      expect.objectContaining({ status: "OPEN" }),
    );
    await screen.findByText("Bread");
  });

  it("changes nothing when you drop an open card on Overdue", async () => {
    getTasks.mockResolvedValue([milk]);
    render(<TasksPage />);

    await dragCard("Milk", "overdue");

    expect(changeTask).not.toHaveBeenCalled();
    expect(findCard("open", "Milk")).toBeTruthy();
  });

  it("allows a drop as soon as a card enters a column", async () => {
    getTasks.mockResolvedValue([milk]);
    render(<TasksPage />);
    await screen.findByText("Milk");

    const isAllowed = !fireEvent.dragEnter(screen.getByTestId("column-done"), {
      dataTransfer: { types: [TASK_DRAG_TYPE] },
    });

    expect(isAllowed).toBe(true);
  });

  it("ignores other things that you drag over a column", async () => {
    getTasks.mockResolvedValue([milk]);
    render(<TasksPage />);
    await screen.findByText("Milk");

    const isAllowed = !fireEvent.dragOver(screen.getByTestId("column-done"), {
      dataTransfer: { types: ["text/plain"] },
    });

    expect(isAllowed).toBe(false);
  });

  it("shows the message when a move fails, and the card stays", async () => {
    getTasks.mockResolvedValue([milk]);
    changeTask.mockRejectedValue(new Error("There is no such task."));
    render(<TasksPage />);

    await dragCard("Milk", "done");

    expect((await screen.findByRole("alert")).textContent).toBe(
      "There is no such task.",
    );
    expect(findCard("open", "Milk")).toBeTruthy();
  });

  it("sends an edit without a status, so a done task stays done", async () => {
    getTasks.mockResolvedValue([bread]);
    changeTask.mockResolvedValue();
    render(<TasksPage />);

    await userEvent.click(await screen.findByTestId("task-card-edit"));
    await userEvent.type(screen.getByLabelText("Title"), " and butter");
    await userEvent.click(screen.getByRole("button", { name: "Save" }));

    expect(changeTask).toHaveBeenCalledWith(2, {
      title: "Bread and butter",
      dueDate: "2027-01-10",
      priority: "HIGH",
    });
  });

  it("closes the edit window with Cancel, without a change", async () => {
    getTasks.mockResolvedValue([milk]);
    render(<TasksPage />);

    await userEvent.click(await screen.findByTestId("task-card-edit"));
    await userEvent.click(screen.getByRole("button", { name: "Cancel" }));

    expect(screen.queryByTestId("task-dialog")).toBeNull();
    expect(changeTask).not.toHaveBeenCalled();
  });
});
