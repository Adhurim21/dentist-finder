import {useEffect, useState} from "react";
import type {AppointmentStatus} from "../../api/appointmentsApi";
import {cancelByDentist, type DentistSlot, getDentistSlots, saveDentistNote} from "../../api/dentistApi";
import PhoneNumber from "../PhoneNumber";

function AppointmentsTab({dentistId}: {dentistId: number}) {
    const [slots, setSlots] = useState<DentistSlot[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")
    const [filter, setFilter] = useState<AppointmentStatus>("BOOKED")
    const [reloadKey, setReloadKey] = useState(0)
    const [drafts, setDrafts] = useState<Record<number, string>>({})   // slotId -> unsaved note text
    const [cancellingId, setCancellingId] = useState<number | null>(null)
    const [reason, setReason] = useState("")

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

    async function handleSubmitNote(slot: DentistSlot) {
        try {
            await saveDentistNote(slot.id, dentistId, drafts[slot.id] ?? slot.dentistNote ?? "")
            setReloadKey((key) => key + 1)
        } catch (e) {
            setError((e as Error).message)
        }
    }

    async function handleCancel(slot: DentistSlot) {
        try {
            await cancelByDentist(slot.id, dentistId, reason)
            setCancellingId(null)
            setReloadKey((key) => key + 1)
        } catch (e) {
            setError((e as Error).message)
        }
    }

    const shown = slots
        .filter((slot) => slot.status === filter)
        .sort((a, b) => filter === "BOOKED" ? a.startTime.localeCompare(b.startTime) : b.startTime.localeCompare(a.startTime))

    // Completed visits this patient had with you before this appointment, newest first
    function earlierVisits(slot: DentistSlot) {
        return slots
            .filter((s) => s.patient?.id === slot.patient?.id && s.status === "COMPLETED" && s.startTime < slot.startTime)
            .sort((a, b) => b.startTime.localeCompare(a.startTime))
    }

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
            {shown.map((slot) => {
                const earlier = earlierVisits(slot)
                const lastVisit = earlier[0]
                return (
                <article key={slot.id} className="dentist-card">
                    <div className="dentist-info">
                        <p>{statusLabel[slot.status]}: {new Date(slot.startTime).toLocaleString([], { dateStyle: "medium", timeStyle: "short" })}</p>
                        <div className="dentist-header">
                            <h2>{slot.patient ? `${slot.patient.firstName} ${slot.patient.lastName}` : "Deleted patient"}</h2>
                        </div>
                        {slot.cancelledByDentist && <p>Cancelled by the dentist</p>}
                        {slot.cancelledByDentist === false && <p>{slot.rescheduled ? "Moved to another time by the patient" : "Cancelled by the patient"}</p>}
                        {slot.cancellationReason && <p>Reason: "{slot.cancellationReason}"</p>}
                        {slot.patient && <p className="dentist-location"><PhoneNumber phone={slot.patient.phone} /></p>}
                        {slot.patient?.insurancePlanName && <p>{slot.patient.insurancePlanName}</p>}

                        {slot.status === "BOOKED" && (
                            <>
                                <p>
                                    {earlier.length === 0
                                        ? "First visit"
                                        : `Returning patient · ${earlier.length} previous ${earlier.length === 1 ? "visit" : "visits"}`}
                                </p>
                                {lastVisit?.dentistNote && (
                                    <p>Last visit ({new Date(lastVisit.startTime).toLocaleDateString()}): "{lastVisit.dentistNote}"</p>
                                )}
                            </>
                        )}

                        {slot.bookedSpecialty && <p>Visit for: {slot.bookedSpecialty}</p>}
                        {slot.bookedInsurancePlan && <p>Insurance for this visit: {slot.bookedInsurancePlan}</p>}
                        {slot.patientNote && <p>Patient note: "{slot.patientNote}"</p>}

                        {slot.status === "BOOKED" && cancellingId !== slot.id && (
                            <div className="edit-appointment-actions">
                                <button type="button" onClick={() => { setCancellingId(slot.id); setReason("") }}>Cancel appointment</button>
                            </div>
                        )}

                        {slot.status === "BOOKED" && cancellingId === slot.id && (
                            <div className="edit-note">
                                <textarea
                                    value={reason}
                                    onChange={(e) => setReason(e.target.value)}
                                    aria-label="Reason for cancelling"
                                    placeholder="Reason for cancelling (the patient will see it)"
                                    rows={3}
                                    maxLength={255}
                                />
                                <div className="edit-appointment-actions">
                                    <button type="button" disabled={!reason.trim()} onClick={() => handleCancel(slot)}>Confirm cancellation</button>
                                    <button type="button" onClick={() => setCancellingId(null)}>Keep appointment</button>
                                </div>
                            </div>
                        )}

                        {slot.status === "COMPLETED" && (
                            <div className="edit-note">
                                <textarea
                                    value={drafts[slot.id] ?? slot.dentistNote ?? ""}
                                    onChange={(e) => setDrafts({...drafts, [slot.id]: e.target.value})}
                                    placeholder="Note about the visit"
                                    rows={4}
                                    maxLength={255}
                                />
                                <div className="edit-appointment-actions">
                                    <button type="button" onClick={() => handleSubmitNote(slot)}>Submit note</button>
                                </div>
                            </div>
                        )}
                    </div>
                </article>
                )
            })}

            {loading && <p>Loading…</p>}
            {error && <p className="login-error" role="alert">{error}</p>}
            {!loading && !error && shown.length === 0 && <p>No appointments here</p>}
        </section>
    )
}
export default AppointmentsTab
