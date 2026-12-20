import "../App.css"
import { useState } from "react"
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom"
import { bookSlot } from "../api/dentistApi"

type BookingState = {
    slotId: number
    patientId: number
    dentistName: string
    startTime: string
    endTime: string
    clinicName: string
    address: string
    note: string
    specialty?: string
    insurancePlan?: string
}

function formatTime(dateTime: string) {
    return new Date(dateTime).toLocaleTimeString("en-US", { hour: "numeric", minute: "2-digit" })
}

function BookingConfirmed() {
    const location = useLocation()
    const navigate = useNavigate()
    const booking = location.state as BookingState | null
    const [confirmed, setConfirmed] = useState(false)
    const [saving, setSaving] = useState(false)
    const [error, setError] = useState("")

    if (!booking) {
        return <Navigate to="/" replace />
    }

    async function handleConfirm() {
        setSaving(true)
        setError("")
        try {
            await bookSlot(booking!.slotId, booking!.patientId, booking!.note, booking!.specialty, booking!.insurancePlan)
            setConfirmed(true)
        } catch (e) {
            setError((e as Error).message)
        } finally {
            setSaving(false)
        }
    }

    const date = new Date(booking.startTime).toLocaleDateString("en-US", {
        weekday: "short",
        month: "short",
        day: "numeric",
    })

    return (
        <div className="booking-confirmed-page">
            <div className="booking-confirmed-card">
                {confirmed ? (
                    <>
                        <div className="tick-icon">✓</div>
                        <h1 className="booking-confirmed-title">Booking confirmed</h1>
                        <p className="sub-title">Great, your appointment is all set.</p>
                    </>
                ) : (
                    <>
                        <h1 className="booking-confirmed-title">Review your booking</h1>
                        <p className="sub-title">Check the details, then confirm.</p>
                    </>
                )}

                <div className="booking-details">
                    <h3>Booking details</h3>
                    <div className="booking-detail-row">
                        <span>Dentist</span>
                        <span>{booking.dentistName}</span>
                    </div>
                    <div className="booking-detail-row">
                        <span>Date</span>
                        <span>{date}</span>
                    </div>
                    <div className="booking-detail-row">
                        <span>Time</span>
                        <span>
                            {formatTime(booking.startTime)} - {formatTime(booking.endTime)}
                        </span>
                    </div>
                    <div className="booking-detail-row">
                        <span>Clinic</span>
                        <span>{booking.clinicName}</span>
                    </div>
                    <div className="booking-detail-row">
                        <span>Address</span>
                        <span>{booking.address}</span>
                    </div>
                    {booking.specialty && (
                        <div className="booking-detail-row">
                            <span>Specialty</span>
                            <span>{booking.specialty}</span>
                        </div>
                    )}
                    {booking.insurancePlan && (
                        <div className="booking-detail-row">
                            <span>Insurance</span>
                            <span>{booking.insurancePlan}</span>
                        </div>
                    )}
                    {booking.note && (
                        <div className="booking-detail-row">
                            <span>Note</span>
                            <span>{booking.note}</span>
                        </div>
                    )}
                </div>

                {error && <p className="login-error" role="alert">{error}</p>}

                {confirmed ? (
                    <>
                        <Link to="/patient-profile" state={{tab:"my appointment"}} className="btn btn-secondary">
                            Edit appointment
                        </Link>
                        <Link to="/" className="btn btn-primary">
                            Back to home
                        </Link>
                        <p className="booking-email-note">
                            We've sent a confirmation email with your booking details.
                        </p>
                    </>
                ) : (
                    <>
                        <button type="button" className="btn btn-primary" onClick={handleConfirm} disabled={saving}>
                            {saving ? "Booking..." : "Confirm"}
                        </button>
                        <button type="button" className="btn btn-secondary" onClick={() => navigate(-1)} disabled={saving}>
                            Back
                        </button>
                    </>
                )}
            </div>
        </div>
    )
}
export default BookingConfirmed
