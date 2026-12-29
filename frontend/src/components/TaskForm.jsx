import { useState } from "react";
import { PRIORITY_LABELS } from "../utils/labels.js";
import LabelOptions from "./LabelOptions.jsx";

const EMPTY_TASK = { title: "", dueDate: "", priority: "MEDIUM" };

/** The form to add a task, or to edit the given one. */
const TaskForm = ({ task, onSave, onCancel }) => {
  const [values, setValues] = useState(() => {
    const { title, dueDate, priority } = task ?? EMPTY_TASK;
    return { title, dueDate, priority };
  });
  const [errorMessage, setErrorMessage] = useState("");
  const [isSaving, setIsSaving] = useState(false);

  const handleChange = ({ target }) =>
    setValues({ ...values, [target.name]: target.value });

  const handleSubmit = async (event) => {
    event.preventDefault();
    setIsSaving(true);
    setErrorMessage("");
    try {
      await onSave(values);
    } catch (error) {
      setErrorMessage(error.message);
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <form
      className="task-form"
      onSubmit={handleSubmit}
      data-testid={task ? "task-edit-form" : "task-add-form"}
    >
      {/* Locked while saving, because the window then closes and new text would get lost. */}
      <fieldset disabled={isSaving}>
        <label className="title-field">
          Title
          <input
            name="title"
            value={values.title}
            onChange={handleChange}
            maxLength={200}
            required
            data-testid="task-form-title"
          />
        </label>
        <label>
          Due date
          <input
            type="date"
            name="dueDate"
            value={values.dueDate}
            onChange={handleChange}
            min="2000-01-01"
            max="2100-12-31"
            required
            data-testid="task-form-due-date"
          />
        </label>
        <label>
          Priority
          <select
            name="priority"
            value={values.priority}
            onChange={handleChange}
            data-testid="task-form-priority"
          >
            <LabelOptions labels={PRIORITY_LABELS} />
          </select>
        </label>
        <div className="form-buttons">
          <button
            type="submit"
            className="primary"
            data-testid="task-form-save"
          >
            {task ? "Save" : "Create"}
          </button>
          <button
            type="button"
            onClick={onCancel}
            data-testid="task-form-cancel"
          >
            Cancel
          </button>
        </div>
      </fieldset>
      {errorMessage && (
        <p className="error" role="alert">
          {errorMessage}
        </p>
      )}
    </form>
  );
};

export default TaskForm;
