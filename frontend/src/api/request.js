const UNREACHABLE_MESSAGE = "The app cannot be reached. Is it still running?";
const UNKNOWN_ERROR_MESSAGE = "Something went wrong";

const send = async (path, options) => {
  try {
    return await fetch(path, options);
  } catch (error) {
    throw new Error(UNREACHABLE_MESSAGE, { cause: error });
  }
};

const readErrorMessage = async (response) => {
  try {
    const problem = await response.json();
    return problem.detail || UNKNOWN_ERROR_MESSAGE;
  } catch {
    // The answer is not JSON, so there is no message from the server to show.
    return UNKNOWN_ERROR_MESSAGE;
  }
};

/** Sends one request to the server. Every failure becomes an Error with a message to show. */
export const request = async (path, method = "GET", body = undefined) => {
  const response = await send(path, {
    method,
    headers: body && { "Content-Type": "application/json" },
    body: body && JSON.stringify(body),
  });
  if (!response.ok) {
    throw new Error(await readErrorMessage(response));
  }
  const hasNoContent = response.status === 204;
  return hasNoContent ? null : response.json();
};
