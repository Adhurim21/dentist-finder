import "../App.css"
import { Link, Navigate, useLocation } from "react-router-dom"

type BookingState = {
    dentistName: string
    startTime: string
    endTime: string
    clinicName: string
    address: string
    note: string
}

function formatTime(dateTime: string) {
    return new Date(dateTime).toLocaleTimeString("en-US", { hour: "numeric", minute: "2-digit" })
}

function BookingConfirmed() {
    const location = useLocation()
    const booking = location.state as BookingState | null

    if (!booking) {
        return <Navigate to="/" replace />
    }

    const date = new Date(booking.startTime).toLocaleDateString("en-US", {
        weekday: "short",
        month: "short",
        day: "numeric",
    })

    return (
        <div className="booking-confirmed-page">
            <div className="booking-confirmed-card">
                <div className="tick-icon">✓</div>
                <h1 className="booking-confirmed-title">Booking confirmed</h1>
                <p className="sub-title">Great, your appointment is all set.</p>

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
                    {booking.note && (
                        <div className="booking-detail-row">
                            <span>Note</span>
                            <span>{booking.note}</span>
                        </div>
                    )}
                </div>

                <Link to="/" className="btn btn-primary">
                    Back to home
                </Link>

                <p className="booking-email-note">
                    We've sent a confirmation email with your booking details.
                </p>
            </div>
        </div>
    )
}
export default BookingConfirmed
