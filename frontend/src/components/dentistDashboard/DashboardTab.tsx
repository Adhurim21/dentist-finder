function DashboardTab() {
    const stats = [
        "Today",
        "Next 7 days",
        "Open slots left",
        "Completed this month",
    ]

    return (
        <section className="profile-dashboard">
            <div className="dashboard-stats">
                {stats.map((label) => (
                    <div key={label} className="stat-box">
                        <span className="stat-number">–</span>
                        <span className="stat-label">{label}</span>
                    </div>
                ))}
            </div>

            <div className="dashboard-cards">
                <div className="dashboard-card">
                    <div className="dashboard-card-header">
                        <h2>Upcoming consultations</h2>
                    </div>

                    <ul className="consultation-list">
                    </ul>
                </div>

                <div className="dashboard-card">
                    <div className="dashboard-card-header">
                        <h2>Recent cancellations</h2>
                    </div>

                    <ul className="consultation-list">
                    </ul>
                </div>
            </div>
        </section>
    )
}
export default DashboardTab
