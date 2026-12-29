import { describe, expect, it, vi } from "vitest";
import { request } from "./request.js";

const answerWith = (body, status) => {
  const fetchStandIn = vi
    .fn()
    .mockResolvedValue(new Response(body, { status }));
  vi.stubGlobal("fetch", fetchStandIn);
  return fetchStandIn;
};

describe("request", () => {
  it("sends the body as JSON and returns the data", async () => {
    const fetchStandIn = answerWith('{"id": 7}', 201);

    const data = await request("/api/tasks", "POST", { title: "Buy milk" });

    expect(data).toEqual({ id: 7 });
    expect(fetchStandIn).toHaveBeenCalledWith("/api/tasks", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: '{"title":"Buy milk"}',
    });
  });

  it("returns null when the answer has no content", async () => {
    answerWith(null, 204);

    expect(await request("/api/tasks/7", "DELETE")).toBeNull();
  });

  it("passes on the message of the server", async () => {
    answerWith('{"detail": "Priority is missing."}', 400);

    await expect(request("/api/tasks")).rejects.toThrow("Priority is missing.");
  });

  it("has its own message when the error is not JSON", async () => {
    answerWith("<html></html>", 502);

    await expect(request("/api/tasks")).rejects.toThrow("Something went wrong");
  });

  it("says so when the app cannot be reached", async () => {
    vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new TypeError("failed")));

    await expect(request("/api/tasks")).rejects.toThrow(
      "The app cannot be reached",
    );
  });
});
