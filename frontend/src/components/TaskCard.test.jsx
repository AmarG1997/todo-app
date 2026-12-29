import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import TaskCard from "./TaskCard.jsx";

const openTask = {
  id: 7,
  title: "Milk",
  dueDate: "2027-01-10",
  priority: "HIGH",
  status: "OPEN",
};
const doneTask = { ...openTask, status: "DONE" };

describe("TaskCard", () => {
  let handlers;

  beforeEach(() => {
    handlers = { onMove: vi.fn(), onEdit: vi.fn(), onDelete: vi.fn() };
  });

  it("shows the due date, the priority and the number", () => {
    render(<TaskCard task={openTask} {...handlers} />);

    expect(screen.getByText("Due 10 Jan 2027")).toBeTruthy();
    expect(screen.getByText("High")).toBeTruthy();
    expect(screen.getByText("TODO-7")).toBeTruthy();
  });

  it("moves to Done when you tick a task", async () => {
    render(<TaskCard task={openTask} {...handlers} />);

    await userEvent.click(screen.getByRole("checkbox", { name: "Milk" }));

    expect(handlers.onMove).toHaveBeenCalledWith(openTask, "DONE");
  });

  it("moves to Open when you un-tick a task", async () => {
    render(<TaskCard task={doneTask} {...handlers} />);

    await userEvent.click(screen.getByRole("checkbox", { name: "Milk" }));

    expect(handlers.onMove).toHaveBeenCalledWith(doneTask, "OPEN");
  });

  it("asks before it deletes a task", async () => {
    const confirm = vi.spyOn(window, "confirm").mockReturnValueOnce(false);
    render(<TaskCard task={openTask} {...handlers} />);
    const deleteButton = screen.getByRole("button", { name: "Delete Milk" });

    await userEvent.click(deleteButton);
    expect(handlers.onDelete).not.toHaveBeenCalled();

    confirm.mockReturnValueOnce(true);
    await userEvent.click(deleteButton);
    expect(handlers.onDelete).toHaveBeenCalledWith(openTask);
  });
});
