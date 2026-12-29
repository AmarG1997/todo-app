import { getActivity, getSummary } from "../api/summaryApi.js";
import ActivityList from "../components/ActivityList.jsx";
import CountList from "../components/CountList.jsx";
import LoadStatus from "../components/LoadStatus.jsx";
import PriorityBars from "../components/PriorityBars.jsx";
import { useServerData } from "../hooks/useServerData.js";

const hasNoTasks = ({ byStatus }) =>
  Object.values(byStatus).every((count) => count === 0);

/** The page with the totals and the recent activity. */
const SummaryPage = ({ createdCount }) => {
  const summary = useServerData(getSummary, createdCount);
  const activity = useServerData(getActivity, createdCount);

  return (
    <>
      <section className="card">
        <h2>Totals</h2>
        <LoadStatus
          isLoading={summary.isLoading}
          errorMessage={summary.errorMessage}
          emptyMessage={
            summary.data && hasNoTasks(summary.data) ? "No tasks yet." : ""
          }
        />
        {summary.data && (
          <>
            <CountList counts={summary.data.byStatus} />
            <h2>Tasks by priority</h2>
            <PriorityBars counts={summary.data.byPriority} />
          </>
        )}
      </section>
      <section className="card">
        <h2>Recent activity</h2>
        <LoadStatus
          isLoading={activity.isLoading}
          errorMessage={activity.errorMessage}
          emptyMessage={
            activity.data?.length === 0 ? "Nothing has happened yet." : ""
          }
        />
        {activity.data && <ActivityList events={activity.data} />}
      </section>
    </>
  );
};

export default SummaryPage;
