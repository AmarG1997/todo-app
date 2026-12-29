/** Says that data is loading, that something went wrong, or that there is nothing yet. */
const LoadStatus = ({ isLoading, errorMessage, emptyMessage }) => {
  if (errorMessage) {
    return (
      <p className="error" role="alert">
        {errorMessage}
      </p>
    );
  }
  const message = isLoading ? "Loading..." : emptyMessage;
  return message ? (
    <p className="quiet" role="status">
      {message}
    </p>
  ) : null;
};

export default LoadStatus;
