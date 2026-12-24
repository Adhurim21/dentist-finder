import {useEffect, useState} from "react";
import {Link, useNavigate} from "react-router-dom";
import {type Appointment, type AppointmentStatus, getMyAppointments, updateAppointmentNote} from "../../api/appointmentsApi";
import EditAppointmentPanel from "./EditAppointmentPanel";
import PhoneNumber from "../PhoneNumber";

function AppointmentsTab({patientId}: {patientId: number}) {
    const [appointments, setAppointments] = useState<Appointment[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")
    const [filter, setFilter] = useState<AppointmentStatus>("BOOKED")
    const [editingId, setEditingId] = useState<number | null>(null)
    const [reloadKey, setReloadKey] = useState(0)
    const [notingId, setNotingId] = useState<number | null>(null)
    const [noteText, setNoteText] = useState("")
    const navigate = useNavigate()

    useEffect(() => {
        async function loadAppointments() {
            try {
                const data = await getMyAppointments(patientId)
                setAppointments(data)
                setError("")
            } catch (e) {
                setError((e as Error).message)
            } finally {
                setLoading(false)
            }
        }
        loadAppointments()
    }, [patientId, reloadKey])

    // After a reschedule or cancel: close the panel and reload the list
    function handleChanged() {
        setEditingId(null)
        setReloadKey((key) => key + 1)
    }

    function startEditingNote(appointment: Appointment) {
        setNotingId(appointment.id)
        setNoteText(appointment.patientNote ?? "")
    }

    async function handleSaveNote(appointmentId: number) {
        try {
            await updateAppointmentNote(appointmentId, patientId, noteText)
            setNotingId(null)
            setReloadKey((key) => key + 1)
        } catch (e) {
            setError((e as Error).message)
        }
    }

    const shown = appointments.filter((appointment) => appointment.status === filter)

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
            {shown.map((appointment) => (
                <article key={appointment.id} className="dentist-card">
                    <div className="dentist-info">
                        <div className="dentist-header">
                            <div className="dentist-image-box">
                                {appointment.dentist.firstName[0]}
                                {appointment.dentist.lastName[0]}
                            </div>
                            <h2>
                                <Link to={`/dentist/${appointment.dentist.id}`} className="dentist-name-link">
                                    Dr. {appointment.dentist.firstName} {appointment.dentist.lastName}
                                </Link>
                            </h2>
                        </div>
                        <p>{appointment.dentist.clinicName}</p>
                        <p className="dentist-location">{appointment.dentist.address}</p>
                        <p className="dentist-location"><PhoneNumber phone={appointment.dentist.phone} /></p>
                        <p>{statusLabel[appointment.status]}: {new Date(appointment.startTime).toLocaleString([], { dateStyle: "medium", timeStyle: "short" })}</p>
                        {appointment.cancelledByDentist && <p>Cancelled by the dentist</p>}
                        {appointment.rescheduled && <p>You moved this to another time</p>}
                        {appointment.cancellationReason && <p>Reason: "{appointment.cancellationReason}"</p>}

                        {appointment.status === "BOOKED" && (
                            <>
                                <button type="button" onClick={() => setEditingId(appointment.id)}>Edit appointment</button>
                                <button type="button" onClick={() => startEditingNote(appointment)}>Edit notes</button>
                            </>
                        )}

                        {appointment.status == "CANCELLED" && (
                            <>
                                <button type="button" onClick={() => navigate(`/dentist/${appointment.dentist.id}`)}>Book again</button>
                                <button type="button" onClick={() => navigate(`/search?city=${encodeURIComponent(appointment.dentist.city)}`)}>Find Other Dentist</button>
                            </>
                        )}

                        {appointment.status == "COMPLETED" && (
                            <>
                                <button type="button" onClick={() => navigate(`/dentist/${appointment.dentist.id}`)}>Book again</button>
                            </>
                        )}


                        {notingId === appointment.id && (
                            <div className="edit-note">
                                <textarea
                                    value={noteText}
                                    onChange={(e) => setNoteText(e.target.value)}
                                    placeholder="Note for your dentist"
                                    rows={4}
                                />
                                <div className="edit-appointment-actions">
                                    <button type="button" onClick={() => handleSaveNote(appointment.id)}>Save note</button>
                                    <button type="button" onClick={() => setNotingId(null)}>Close</button>
                                </div>
                            </div>
                        )}
                    </div>
                    {editingId === appointment.id && (
                        <EditAppointmentPanel
                            appointment={appointment}
                            patientId={patientId}
                            onClose={() => setEditingId(null)}
                            onChanged={handleChanged}
                        />
                    )}
                </article>
            ))}

            {loading && <p>Loading…</p>}
            {error && <p className="login-error" role="alert">{error}</p>}
            {!loading && !error && shown.length === 0 && <p>No appointments here</p>}
        </section>
    )
}
export default AppointmentsTab