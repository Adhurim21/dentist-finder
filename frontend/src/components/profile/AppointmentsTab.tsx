import {useEffect, useState} from "react";
import {type Appointment, type AppointmentStatus, getMyAppointments} from "../../api/appointmentsApi";

function AppointmentsTab({patientId}: {patientId: number}) {
    const [appointments, setAppointments] = useState<Appointment[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")
    const [filter, setFilter] = useState<AppointmentStatus>("BOOKED")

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
    }, [patientId])

    const shown = appointments.filter((appointment) => appointment.status === filter)

    return (
        <section className="profile-appointment">
            <div className="appointment-filters">
                <button type="button" className={filter === "BOOKED" ? "active" : ""} onClick={() => setFilter("BOOKED")}>Upcoming</button>
                <button type="button" className={filter === "COMPLETED" ? "active" : ""} onClick={() => setFilter("COMPLETED")}>Completed</button>
                <button type="button" className={filter === "CANCELLED" ? "active" : ""} onClick={() => setFilter("CANCELLED")}>Cancelled</button>
            </div>
            {filter==="BOOKED" &&shown.map((appointment) => (
                <article key={appointment.id} className="dentist-card">
                    <div className="dentist-info">
                        <div className="dentist-header">
                            <div className="dentist-image-box">
                                {appointment.dentist.firstName[0]}
                                {appointment.dentist.lastName[0]}
                            </div>
                            <h2>Dr. {appointment.dentist.firstName} {appointment.dentist.lastName}</h2>
                        </div>
                        <p>{appointment.dentist.clinicName}</p>
                        <p className="dentist-location">📍 {appointment.dentist.address}</p>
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
