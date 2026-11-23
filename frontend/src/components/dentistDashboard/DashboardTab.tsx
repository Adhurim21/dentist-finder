import {useEffect, useState} from "react";
import {type DentistSlot, getBookedSlotsOnDay} from "../../api/dentistApi";

function DashboardTab({dentistId}: {dentistId: number}) {
    const [todaySlots, setTodaySlots] = useState<DentistSlot[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")

    useEffect(() => {
        async function loadToday() {
            try {
                // Washington's date as YYYY-MM-DD ("en-CA" prints the date in that order)
                const today = new Date().toLocaleDateString("en-CA", {timeZone: "America/Los_Angeles"})
                const data = await getBookedSlotsOnDay(dentistId, today)
                setTodaySlots(data)
                setError("")
            } catch (e) {
                setError((e as Error).message)
            } finally {
                setLoading(false)
            }
        }
        loadToday()
    }, [dentistId])

    const stats = [
        {label: "Today's appointments", value: todaySlots.length},
        {label: "Next 7 days", value: "–"},
        {label: "Open slots left", value: "–"},
        {label: "Completed this month", value: "–"},
    ]

    return (
        <section className="profile-dashboard">
            {error && <p className="login-error" role="alert">{error}</p>}

            <div className="dashboard-stats">
                {stats.map((stat) => (
                    <div key={stat.label} className="stat-box">
                        <span className="stat-number">{loading ? "–" : stat.value}</span>
                        <span className="stat-label">{stat.label}</span>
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
