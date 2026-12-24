import {useEffect, useState} from "react";
import {type DentistSlot, getDentistSlots} from "../../api/dentistApi";
import PhoneNumber from "../PhoneNumber";

function DashboardTab({dentistId}: {dentistId: number}) {
    const [slots, setSlots] = useState<DentistSlot[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")

    useEffect(() => {
        async function loadSlots() {
            try {
                setSlots(await getDentistSlots(dentistId))
                setError("")
            } catch (e) {
                setError((e as Error).message)
            } finally {
                setLoading(false)
            }
        }
        loadSlots()
    }, [dentistId])

    // "Today" is the clinic's today; every slot here belongs to the same dentist
    const timeZone = slots[0]?.dentist.timeZone
    const now = new Date().toLocaleString("sv-SE", {timeZone}).replace(" ", "T")
    const today = now.slice(0, 10)
    const inAWeek = new Date(new Date(today + "T12:00").getTime() + 7 * 24 * 60 * 60 * 1000)
        .toLocaleDateString("en-CA")

    const booked = slots.filter((slot) => slot.status === "BOOKED")

    const upcoming = booked
        .filter((slot) => slot.startTime >= now)
        .sort((a, b) => a.startTime.localeCompare(b.startTime))

    const cancelled = slots
        .filter((slot) => slot.status === "CANCELLED" && !slot.rescheduled)
        .sort((a, b) => b.startTime.localeCompare(a.startTime))

    const stats = [
        {label: "Today’s appointments", value: booked.filter((slot) => slot.startTime.slice(0, 10) === today).length},
        {label: "Next 7 days", value: booked.filter((slot) => slot.startTime.slice(0, 10) >= today && slot.startTime.slice(0, 10) < inAWeek).length},
        {label: "Open slots left today", value: slots.filter((slot) => slot.status === "OPEN" && slot.startTime >= now && slot.startTime.slice(0, 10) === today).length},
        {label: "Completed this month", value: slots.filter((slot) => slot.status === "COMPLETED" && slot.startTime.slice(0, 7) === today.slice(0, 7)).length},
    ]

    function formatDateTime(dateTime: string) {
        return new Date(dateTime).toLocaleString([], {dateStyle: "medium", timeStyle: "short"})
    }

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
                        {upcoming.map((slot) => (
                            <li key={slot.id} className="consultation">
                                <p className="consultation-date">{formatDateTime(slot.startTime)}</p>
                                {slot.patient && (
                                    <div className="dentist-info">
                                        <p className="consultation-patient">{slot.patient.firstName} {slot.patient.lastName}</p>
                                        <p className="dentist-location"><PhoneNumber phone={slot.patient.phone}/></p>
                                        <p className="dentist-location">{slot.patient.email}</p>
                                        {slot.patient.insurancePlanName && <p>{slot.patient.insurancePlanName}</p>}
                                    </div>
                                )}
                                <p className="consultation-note">
                                    {slot.patientNote ? `"${slot.patientNote}"` : "No note from the patient"}
                                </p>
                            </li>
                        ))}
                    </ul>
                </div>

                <div className="dashboard-card">
                    <div className="dashboard-card-header">
                        <h2>Recent cancellations</h2>
                    </div>

                    {!loading && cancelled.length === 0 && <p>No recent cancellations</p>}

                    <ul className="consultation-list">
                        {cancelled.map((slot) => (
                            <li key={slot.id} className="consultation">
                                <p className="consultation-date">{formatDateTime(slot.startTime)}</p>
                                <p className="consultation-patient">
                                    {slot.patient ? `${slot.patient.firstName} ${slot.patient.lastName}` : "Deleted patient"}
                                </p>
                            </li>
                        ))}
                    </ul>
                </div>
            </div>
        </section>
    )
}
export default DashboardTab
