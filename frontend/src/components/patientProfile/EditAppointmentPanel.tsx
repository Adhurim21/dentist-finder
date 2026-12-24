import {useEffect, useState} from "react";
import DayTimesPanel from "../DayTimesPanel";
import type {OpenDay, OpenSlot} from "../DentistCard";
import {getOpenSlots} from "../../api/dentistApi";
import {type Appointment, cancelAppointment, rescheduleAppointment} from "../../api/appointmentsApi";

// Lets the patient pick a new time for a booked appointment, or cancel it
function EditAppointmentPanel({
    appointment,
    patientId,
    onClose,
    onChanged,
}: {
    appointment: Appointment
    patientId: number
    onClose: () => void
    onChanged: () => void
}) {
    const [days, setDays] = useState<OpenDay[]>([])
    const [selectedDay, setSelectedDay] = useState<OpenDay | null>(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")
    const [cancelling, setCancelling] = useState(false)
    const [reason, setReason] = useState("")

    useEffect(() => {
        async function loadOpenDays() {
            try {
                const data = await getOpenSlots(appointment.dentist.id)
                setDays(data)
                setError("")
            } catch (e) {
                setError((e as Error).message)
            } finally {
                setLoading(false)
            }
        }
        loadOpenDays()
    }, [appointment.dentist.id])

    async function handleReschedule(slot: OpenSlot, note: string) {
        try {
            await rescheduleAppointment(appointment.id, slot.id, patientId, note)
            onChanged()
        } catch (e) {
            setError((e as Error).message)
        }
    }

    async function handleCancel() {
        try {
            await cancelAppointment(appointment.id, patientId, reason)
            onChanged()
        } catch (e) {
            setError((e as Error).message)
        }
    }

    return (
        <div className="edit-appointment-panel">
            <p className="slots-title">Pick a new time</p>
            {loading && <p>Loading…</p>}
            {!loading && !error && days.length === 0 && <p>No other times available</p>}

            <div className="slot-list">
                {days.map((openDay) => (
                    <button
                        key={openDay.day}
                        type="button"
                        className="slot"
                        onClick={() => setSelectedDay(openDay)}
                    >
                        <span className="slot-date">
                            {new Date(openDay.day + "T00:00").toLocaleDateString("en-US", {
                                weekday: "short",
                                month: "short",
                                day: "numeric",
                            })}
                        </span>
                        <span className="slot-available">{openDay.slots.length} open</span>
                    </button>
                ))}
            </div>

            {selectedDay && (
                <DayTimesPanel
                    key={selectedDay.day}
                    day={selectedDay}
                    onClose={() => setSelectedDay(null)}
                    onBook={handleReschedule}
                    bookLabel="Confirm new time"
                    initialNote={appointment.patientNote ?? ""}
                />
            )}

            {error && <p className="login-error" role="alert">{error}</p>}

            {cancelling ? (
                <div className="edit-note">
                    <textarea
                        value={reason}
                        onChange={(e) => setReason(e.target.value)}
                        aria-label="Reason for cancelling"
                        placeholder="Reason for cancelling (optional, the dentist will see it)"
                        rows={3}
                        maxLength={255}
                    />
                    <div className="edit-appointment-actions">
                        <button type="button" className="btn-danger" onClick={handleCancel}>Confirm cancellation</button>
                        <button type="button" onClick={() => setCancelling(false)}>Keep appointment</button>
                    </div>
                </div>
            ) : (
                <div className="edit-appointment-actions">
                    <button type="button" className="btn-danger" onClick={() => setCancelling(true)}>Cancel appointment</button>
                    <button type="button" onClick={onClose}>Close</button>
                </div>
            )}
        </div>
    )
}
export default EditAppointmentPanel
