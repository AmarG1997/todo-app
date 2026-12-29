import { useCallback, useEffect, useRef, useState } from "react";

const REFRESH_INTERVAL_MS = 60_000;

/** Loads data at the start, every minute, and when the version changes. */
export const useServerData = (loadData, version) => {
  const [data, setData] = useState(null);
  const [errorMessage, setErrorMessage] = useState("");
  const latestRequestNumber = useRef(0);

  const reload = useCallback(() => {
    latestRequestNumber.current += 1;
    const requestNumber = latestRequestNumber.current;
    // A slow old answer must not replace a newer one.
    const isLatest = () => requestNumber === latestRequestNumber.current;

    const showData = (freshData) => {
      if (isLatest()) {
        setData(freshData);
        setErrorMessage("");
      }
    };
    const showError = (error) => {
      if (isLatest()) {
        setErrorMessage(error.message);
      }
    };
    return loadData().then(showData).catch(showError);
  }, [loadData]);

  useEffect(() => {
    reload();
    const timer = setInterval(reload, REFRESH_INTERVAL_MS);
    return () => clearInterval(timer);
  }, [reload, version]);

  const isLoading = data === null && errorMessage === "";
  return { data, errorMessage, isLoading, reload };
};
