import { useState } from "react"
import { Link, useNavigate } from "react-router-dom"

import DayTimesPanel from "./DayTimesPanel"

export type Dentist = {
    id: number
    firstName: string
    lastName: string
    phone: string
    city: string
    state: string
    zipCode: string
    specialties: string[]
    clinicName:string
    address:string
    acceptedInsurancePlans?: { id: number; name: string }[]   // only on the full dentist record, not in search results
}
export type OpenSlot = { id: number; startTime: string; endTime: string }
export type OpenDay = { day: string; slots: OpenSlot[] }

function DentistCard({ dentist, days }: { dentist: Dentist; days: OpenDay[] }) {
    const navigate = useNavigate()
    const [selectedDay, setSelectedDay] = useState<OpenDay | null>(null)
    const [bookingMessage, setBookingMessage] = useState("")


    const patientId = localStorage.getItem("userId")
    function handleBooking(slot: OpenSlot, note: string) {
        const token = localStorage.getItem("token")
        if (!token) {
            navigate("/login")
            return
        }
        if (localStorage.getItem("role") !== "patient") {
            setBookingMessage("Not a patient can not book")
            return
        }

        navigate("/booking-confirmed", {
            state: {
                slotId: slot.id,
                patientId: Number(patientId),
                dentistName: `Dr. ${dentist.firstName} ${dentist.lastName}`,
                startTime: slot.startTime,
                endTime: slot.endTime,
                clinicName: dentist.clinicName,
                address: dentist.address,
                note: note,
            },
        })
    }

    return (
        <article className="dentist-card">
            <div className="dentist-info">
                <div className="dentist-header">
                    <div className="dentist-image-box">
                        {dentist.firstName[0]}
                        {dentist.lastName[0]}
                    </div>
                    <h2>
                        <Link to={`/dentist/${dentist.id}`} className="dentist-name-link">
                            Dr. {dentist.firstName} {dentist.lastName}
                        </Link>
                    </h2>
                </div>
                <p className="dentist-location">🏥 {dentist.clinicName}</p>
                <p className="dentist-location">
                    📍 {dentist.address}, {dentist.city}, {dentist.state}
                </p>
                <div className="dentist-speciality">
                    <p className="tag">{dentist.specialties.join(" · ")}</p>
                </div>
            </div>

            <div className="dentist-slots">
                <p className="slots-title">Next available</p>
                {days.length === 0 && <p>No availability</p>}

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
            </div>
            {selectedDay && (
                <DayTimesPanel
                    key={selectedDay.day}
                    day={selectedDay}
                    onClose={() => setSelectedDay(null)}
                    onBook={handleBooking}
                />
            )}
            {bookingMessage && (
                <p className="login-error" role="alert">
                    {bookingMessage}
                </p>
            )}
        </article>
    )
}
export default DentistCard