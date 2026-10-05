import { useEffect, useState } from "react"
import { useNavigate } from "react-router-dom"

import DayTimesPanel from "./DayTimesPanel"

export type Dentist = {
    id: number
    firstName: string
    lastName: string
    city: string
    state: string
    specialties: string[]
    clinicName:string
    address:string
}

export type OpenSlot = { id: number; startTime: string; endTime: string }
export type OpenDay = { day: string; slots: OpenSlot[] }

function DentistCard({ dentist }: { dentist: Dentist }) {
    const navigate = useNavigate()
    const [days, setDays] = useState<OpenDay[]>([])
    const [error, setError] = useState("")
    const [loading, setLoading] = useState(true)
    const [selectedDay, setSelectedDay] = useState<OpenDay | null>(null)
    const [bookingMessage, setBookingMessage] = useState("")


    const patientId = localStorage.getItem("userId")
    async function handleBooking(slot: OpenSlot, note: string) {
        const token = localStorage.getItem("token")
        if (!token) {
            navigate("/login")
            return
        }
        if (localStorage.getItem("role") !== "patient") {
            setBookingMessage("Not a patient can not book")
            return
        }

        try {
            const response = await fetch(`/api/slots/${slot.id}/book/${patientId}?patientNote=${encodeURIComponent(note)}`, {
                method: "POST",
                headers: { Authorization: `Bearer ${token}` },
            })
            if (!response.ok) {
                setBookingMessage((await response.text()) || "Booking failed, please try again")
                return
            }
            navigate("/booking-confirmed", {
                state: {
                    dentistName: `Dr. ${dentist.firstName} ${dentist.lastName}`,
                    startTime: slot.startTime,
                    endTime: slot.endTime,
                    clinicName:dentist.clinicName,
                    address:dentist.address,
                    note:note
                },
            })
        } catch {
            setBookingMessage("Something went wrong, please try again")
        }
    }

    useEffect(() => {
        async function loadOpenDays() {
            try {
                const response = await fetch(`/api/dentist/${dentist.id}/slots/open`)
                if (!response.ok) {
                    setError("Could not load availability")
                    return
                }
                const data = await response.json()
                setError("")
                setDays(data)
            } catch {
                setError("Could not load availability")
            } finally {
                setLoading(false)
            }
        }

        loadOpenDays()
    }, [dentist.id])

    return (
        <article className="dentist-card">
            <div className="dentist-info">
                <div className="dentist-header">
                    <div className="dentist-image-box">
                        {dentist.firstName[0]}
                        {dentist.lastName[0]}
                    </div>
                    <h2>
                        Dr. {dentist.firstName} {dentist.lastName}
                    </h2>
                </div>
                <p className="dentist-location">
                    📍 {dentist.city}, {dentist.state}
                </p>
                <div className="dentist-speciality">
                    <p className="tag">{dentist.specialties.join(" · ")}</p>
                </div>
            </div>

            <div className="dentist-slots">
                <p className="slots-title">Next available</p>
                {error && (
                    <p className="login-error" role="alert">
                        {error}
                    </p>
                )}
                {loading && <p>Loading…</p>}
                {!loading && !error && days.length === 0 && <p>No availability</p>}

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