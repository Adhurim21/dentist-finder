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
    timeZone?: string
    specialties: string[]
    clinicName:string
    address:string
    about?: string                                            // written by the dentist; may be empty
    acceptedInsurancePlans?: { id: number; name: string }[]   // only on the full dentist record, not in search results
}
export type OpenSlot = { id: number; startTime: string; endTime: string }
export type OpenDay = { day: string; slots: OpenSlot[] }

function DentistCard({
    dentist,
    days,
    failed = false,
    speciality = "",
    insurancePlan = "",
}: {
    dentist: Dentist
    days: OpenDay[]
    failed?: boolean
    speciality?: string
    insurancePlan?: string
}) {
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
            setBookingMessage("Only patient accounts can book")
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
                specialty: dentist.specialties.find((s) => s.toLowerCase() === speciality.toLowerCase()),
                insurancePlan: insurancePlan,
            },
        })
    }

    return (
        <article
            className="dentist-card"
            onKeyDown={(e) => {
                if (e.key !== "Escape" || !selectedDay) return
                // back to the day button that opened the times
                e.currentTarget.querySelector<HTMLButtonElement>('[aria-expanded="true"]')?.focus()
                setSelectedDay(null)
            }}
        >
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
                <p className="dentist-location">{dentist.clinicName}</p>
                <p className="dentist-location">
                    {dentist.address}, {dentist.city}, {dentist.state}
                </p>
                <div className="dentist-speciality">
                    <p className="tag">{dentist.specialties.join(", ")}</p>
                </div>
            </div>

            <div className="dentist-slots">
                <p className="slots-title">Next available</p>
                {failed && <p>Times could not be loaded. Reload the page to try again.</p>}
                {!failed && days.length === 0 && <p>No availability</p>}

                <div className="slot-list">
                    {days.map((openDay) => (
                        <button
                            key={openDay.day}
                            type="button"
                            className="slot"
                            aria-expanded={selectedDay?.day === openDay.day}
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