import {useEffect, useState} from "react";
import {deleteSlot, type DentistSlot, getDentistSlots} from "../../api/dentistApi";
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

    async function handleDelete(slotId: number) {
        try {
            await deleteSlot(slotId, dentistId)
            setSlots((current) => current.filter((slot) => slot.id !== slotId))
            setError("")
        } catch (e) {
            setError((e as Error).message)
        }
    }

    // Open slots still ahead on the clinic's clock, grouped by day
    const timeZone = slots[0]?.dentist.timeZone
    const now = new Date().toLocaleString("sv-SE", {timeZone}).replace(" ", "T")
    const openByDay = new Map<string, DentistSlot[]>()
    slots
        .filter((slot) => slot.status === "OPEN" && slot.startTime >= now)
        .sort((a, b) => a.startTime.localeCompare(b.startTime))
        .forEach((slot) => {
            const day = slot.startTime.slice(0, 10)
            openByDay.set(day, [...(openByDay.get(day) ?? []), slot])
        })

    return (
        <section className="profile-dashboard">
            {error && <p className="login-error" role="alert">{error}</p>}

            <div className="dashboard-cards">
                <div className="dashboard-card">
                    <div className="dashboard-card-header">
                        <h2>Add Slots Available</h2>
                    </div>
                    <AddSlotsForm dentistId={dentistId} onCreated={(newSlots) => setSlots((current) => [...current, ...newSlots])}/>
                </div>

                <div className="dashboard-card">
                    <div className="dashboard-card-header">
                        <h2>Open slots</h2>
                    </div>
                    {loading && <p>Loading…</p>}
                    {!loading && openByDay.size === 0 && <p>No open slots</p>}
                    {[...openByDay].map(([day, daySlots]) => (
                        <div key={day} className="open-day">
                            <h3>{new Date(day + "T00:00").toLocaleDateString("en-US", {weekday: "short", month: "short", day: "numeric"})}</h3>
                            <div className="skip-chips">
                                {daySlots.map((slot) => {
                                    const time = new Date(slot.startTime).toLocaleTimeString("en-US", {hour: "numeric", minute: "2-digit"})
                                    return (
                                        <span key={slot.id} className="skip-chip">
                                            {time}
                                            <button type="button" aria-label={`Delete ${time} on ${day}`} onClick={() => handleDelete(slot.id)}>✕</button>
                                        </span>
                                    )
                                })}
                            </div>
                        </div>
                    ))}
                </div>
            </div>
        </section>
    )
}
export default ScheduleTab
