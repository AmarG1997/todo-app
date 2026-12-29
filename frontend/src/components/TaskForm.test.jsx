import { act, fireEvent, render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import TaskForm from "./TaskForm.jsx";

const milk = { id: 7, title: "Milk", dueDate: "2027-01-10", priority: "HIGH" };

const fillIn = async (title, dueDate, priority) => {
  await userEvent.type(screen.getByLabelText("Title"), title);
  fireEvent.change(screen.getByLabelText("Due date"), {
    target: { value: dueDate },
  });
  await userEvent.selectOptions(screen.getByLabelText("Priority"), priority);
};

describe("TaskForm", () => {
  it("sends the values", async () => {
    const handleSave = vi.fn().mockResolvedValue();
    render(<TaskForm onSave={handleSave} onCancel={vi.fn()} />);

    await fillIn("Milk", "2027-01-10", "High");
    await userEvent.click(screen.getByRole("button", { name: "Create" }));

    expect(handleSave).toHaveBeenCalledWith({
      title: "Milk",
      dueDate: "2027-01-10",
      priority: "HIGH",
    });
  });

  it("shows the server's message and keeps what you typed", async () => {
    const handleSave = vi.fn().mockRejectedValue(new Error("Title is wrong."));
    render(<TaskForm onSave={handleSave} onCancel={vi.fn()} />);

    await fillIn("Milk", "2027-01-10", "Low");
    await userEvent.click(screen.getByRole("button", { name: "Create" }));

    expect((await screen.findByRole("alert")).textContent).toBe(
      "Title is wrong.",
    );
    expect(screen.getByLabelText("Title").value).toBe("Milk");
  });

  it("is locked while the task is being saved", async () => {
    let finishSaving;
    const handleSave = () =>
      new Promise((resolve) => {
        finishSaving = resolve;
      });
    render(<TaskForm onSave={handleSave} onCancel={vi.fn()} />);
    await fillIn("Milk", "2027-01-10", "High");
    await userEvent.click(screen.getByRole("button", { name: "Create" }));

    await userEvent.type(screen.getByLabelText("Title"), " and bread");
    expect(screen.getByLabelText("Title").value).toBe("Milk");
    expect(screen.getByRole("group").disabled).toBe(true);

    await act(async () => finishSaving());
    expect(screen.getByRole("group").disabled).toBe(false);
  });

  it("does not send a form without a title and a due date", async () => {
    const handleSave = vi.fn();
    render(<TaskForm onSave={handleSave} onCancel={vi.fn()} />);

    await userEvent.click(screen.getByRole("button", { name: "Create" }));

    expect(handleSave).not.toHaveBeenCalled();
    expect(screen.getByLabelText("Title").validity.valueMissing).toBe(true);
    expect(screen.getByLabelText("Due date").validity.valueMissing).toBe(true);
  });

  it("fills in the values when you edit, and can be cancelled", async () => {
    const handleCancel = vi.fn();
    render(<TaskForm task={milk} onSave={vi.fn()} onCancel={handleCancel} />);

    expect(screen.getByLabelText("Title").value).toBe("Milk");
    expect(screen.getByLabelText("Due date").value).toBe("2027-01-10");
    expect(screen.getByLabelText("Priority").value).toBe("HIGH");
    await userEvent.click(screen.getByRole("button", { name: "Cancel" }));
    expect(handleCancel).toHaveBeenCalledOnce();
  });
});
