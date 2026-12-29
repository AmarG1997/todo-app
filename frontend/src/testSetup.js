import { cleanup } from "@testing-library/react";
import { afterEach, vi } from "vitest";

// Each test starts with an empty page and without stand-ins from the test before it.
afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
  vi.unstubAllGlobals();
});

// jsdom has no showModal(). Real browsers do, so the window is also checked in Chrome.
HTMLDialogElement.prototype.showModal = function showModal() {
  this.open = true;
};
