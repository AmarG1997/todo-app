/** The menu with the links to the two pages. */
const SideMenu = ({ summaryPath, isSummary }) => (
  <nav className="side-menu" aria-label="Pages">
    <a
      href="/"
      aria-current={isSummary ? undefined : "page"}
      data-testid="nav-tasks-link"
    >
      Board
    </a>
    <a
      href={summaryPath}
      aria-current={isSummary ? "page" : undefined}
      data-testid="nav-summary-link"
    >
      Summary
    </a>
  </nav>
);

export default SideMenu;
