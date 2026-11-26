import {useEffect, useState} from "react";
import {type DentistSlot, getDentistSlots} from "../../api/dentistApi";
import AddSlotsForm from "./AddSlotsForm";

function ScheduleTab({dentistId}: {dentistId: number}) {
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

    const now = new Date().toLocaleString("sv-SE", {timeZone: "America/Los_Angeles"}).replace(" ", "T")
    const openSlots = slots
        .filter((slot) => slot.status === "OPEN" && slot.startTime >= now)
        .sort((a, b) => a.startTime.localeCompare(b.startTime))

    function formatDateTime(dateTime: string) {
        return new Date(dateTime).toLocaleString([], {dateStyle: "medium", timeStyle: "short"})
    }

    return (
        <section className="profile-dashboard">
            {error && <p className="login-error" role="alert">{error}</p>}

            <div className="dashboard-cards">
                <div className="dashboard-card">
                    <div className="dashboard-card-header">
                        <h2>Add a slot</h2>
                    </div>
                    <AddSlotsForm dentistId={dentistId} onCreated={(slot) => setSlots([...slots, slot])}/>
                </div>

                <div className="dashboard-card">
                    <div className="dashboard-card-header">
                        <h2>Open slots</h2>
                    </div>
                    {!loading && openSlots.length === 0 && <p>No open slots yet.</p>}
                    <ul className="consultation-list">
                        {openSlots.map((slot) => (
                            <li key={slot.id} className="consultation">
                                <p className="consultation-date">{formatDateTime(slot.startTime)}</p>
                            </li>
                        ))}
                    </ul>
                </div>
            </div>
        </section>
    )
}
export default ScheduleTab
