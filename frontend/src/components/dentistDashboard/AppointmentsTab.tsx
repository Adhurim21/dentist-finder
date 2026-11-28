import {useEffect, useState} from "react";
import type {AppointmentStatus} from "../../api/appointmentsApi";
import {completeSlot, type DentistSlot, getDentistSlots} from "../../api/dentistApi";
import PhoneNumber from "../PhoneNumber";

function AppointmentsTab({dentistId}: {dentistId: number}) {
    const [slots, setSlots] = useState<DentistSlot[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")
    const [filter, setFilter] = useState<AppointmentStatus>("BOOKED")
    const [reloadKey, setReloadKey] = useState(0)
    const [completingId, setCompletingId] = useState<number | null>(null)
    const [noteText, setNoteText] = useState("")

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
    }, [dentistId, reloadKey])

    function startCompleting(slot: DentistSlot) {
        setCompletingId(slot.id)
        setNoteText(slot.dentistNote ?? "")
    }

    async function handleComplete(slotId: number) {
        try {
            await completeSlot(slotId, dentistId, noteText)
            setCompletingId(null)
            setReloadKey((key) => key + 1)
        } catch (e) {
            setError((e as Error).message)
        }
    }

    const shown = slots
        .filter((slot) => slot.status === filter)
        .sort((a, b) => filter === "BOOKED" ? a.startTime.localeCompare(b.startTime) : b.startTime.localeCompare(a.startTime))

    const statusLabel: Record<AppointmentStatus, string> = {
        BOOKED: "Upcoming",
        COMPLETED: "Completed",
        CANCELLED: "Cancelled",
        OPEN: "",
    }

    return (
        <section className="profile-appointment">
            <div className="appointment-filters">
                <button type="button" className={filter === "BOOKED" ? "active" : ""} onClick={() => setFilter("BOOKED")}>Upcoming</button>
                <button type="button" className={filter === "COMPLETED" ? "active" : ""} onClick={() => setFilter("COMPLETED")}>Completed</button>
                <button type="button" className={filter === "CANCELLED" ? "active" : ""} onClick={() => setFilter("CANCELLED")}>Cancelled</button>
            </div>
            {shown.map((slot) => (
                <article key={slot.id} className="dentist-card">
                    <div className="dentist-info">
                        <div className="dentist-header">
                            <div className="dentist-image-box">
                                {slot.patient?.firstName[0]}
                                {slot.patient?.lastName[0]}
                            </div>
                            <h2>{slot.patient?.firstName} {slot.patient?.lastName}</h2>
                        </div>
                        {slot.patient && <p className="dentist-location">📞 <PhoneNumber phone={slot.patient.phone} /></p>}
                        <p>🗓️ {statusLabel[slot.status]}: {new Date(slot.startTime).toLocaleString([], { dateStyle: "medium", timeStyle: "short" })}</p>
                        {slot.patientNote && <p>Patient note: "{slot.patientNote}"</p>}
                        {slot.status === "COMPLETED" && slot.dentistNote && <p>Your note: "{slot.dentistNote}"</p>}

                        {slot.status === "BOOKED" && (
                            <button type="button" onClick={() => startCompleting(slot)}>Complete</button>
                        )}

                        {completingId === slot.id && (
                            <div className="edit-note">
                                <textarea
                                    value={noteText}
                                    onChange={(e) => setNoteText(e.target.value)}
                                    placeholder="Note about the visit"
                                    rows={4}
                                />
                                <div className="edit-appointment-actions">
                                    <button type="button" onClick={() => handleComplete(slot.id)}>Mark complete</button>
                                    <button type="button" onClick={() => setCompletingId(null)}>Close</button>
                                </div>
                            </div>
                        )}
                    </div>
                </article>
            ))}

            {loading && <p>Loading...</p>}
            {error && <p className="login-error" role="alert">{error}</p>}
            {!loading && !error && shown.length === 0 && <p>No appointments here</p>}
        </section>
    )
}
export default AppointmentsTab
