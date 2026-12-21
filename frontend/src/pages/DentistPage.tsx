import { useEffect, useState } from "react"
import { useNavigate, useParams } from "react-router-dom"
import DayTimesPanel from "../components/DayTimesPanel"
import DentistProfileCard from "../components/DentistProfileCard"
import type { Dentist, OpenDay, OpenSlot } from "../components/DentistCard"
import { getDentistProfile, getOpenSlots } from "../api/dentistApi"

function DentistPage() {
    const { id } = useParams()
    const navigate = useNavigate()
    const [dentist, setDentist] = useState<Dentist | null>(null)
    const [error, setError] = useState("")
    const [loading, setLoading] = useState(true)

    const [days, setDays] = useState<OpenDay[]>([])
    const [slotsError, setSlotsError] = useState("")
    const [slotsLoading, setSlotsLoading] = useState(true)
    const [selectedDay, setSelectedDay] = useState<OpenDay | null>(null)
    const [bookingMessage, setBookingMessage] = useState("")
    const [chosenSpecialty, setChosenSpecialty] = useState("")
    const [chosenPlanId, setChosenPlanId] = useState("")

    useEffect(() => {
        async function loadDentist() {
            setLoading(true)
            try {
                const data = await getDentistProfile(Number(id))
                setDentist(data)
                setError("")
            } catch (e) {
                setError((e as Error).message)
            } finally {
                setLoading(false)
            }
        }
        loadDentist()
    }, [id])

    // Copied from DentistCard: the open days for the squares
    useEffect(() => {
        async function loadOpenDays() {
            try {
                const data = await getOpenSlots(Number(id))
                setSlotsError("")
                setDays(data)
            } catch {
                setSlotsError("Could not load availability")
            } finally {
                setSlotsLoading(false)
            }
        }
        loadOpenDays()
    }, [id])

    // Copied from DentistCard
    function handleBooking(slot: OpenSlot, note: string) {
        if (!dentist) return
        const token = localStorage.getItem("token")
        if (!token) {
            navigate("/login")
            return
        }
        if (localStorage.getItem("role") !== "patient") {
            setBookingMessage("Not a patient can not book")
            return
        }

        const plan = plans.find((p) => String(p.id) === chosenPlanId)

        navigate("/booking-confirmed", {
            state: {
                slotId: slot.id,
                patientId: Number(localStorage.getItem("userId")),
                dentistName: `Dr. ${dentist.firstName} ${dentist.lastName}`,
                startTime: slot.startTime,
                endTime: slot.endTime,
                clinicName: dentist.clinicName,
                address: dentist.address,
                note: note,
                specialty: chosenSpecialty,
                insurancePlan: plan?.name ?? "",
            },
        })
    }

    if (loading) return <p>Loading…</p>
    if (error)
        return (
            <p className="login-error" role="alert">
                {error}
            </p>
        )
    if (!dentist) return <p>Dentist not found</p>

    const plans = dentist.acceptedInsurancePlans ?? []

    return (
        <div className="search-page dentist-profile">
            <DentistProfileCard dentist={dentist} openDayCount={days.length} />

            <div className="dentist-profile-right profile-card">
            <h2 className="booking-title">Book an appointment for free</h2>

            <div className="booking-field">
                <label htmlFor="booking-specialty">Specialty</label>
                <select
                    id="booking-specialty"
                    value={chosenSpecialty}
                    onChange={(e) => setChosenSpecialty(e.target.value)}
                >
                    <option value="">Choose a specialty</option>
                    {dentist.specialties.map((item) => (
                        <option key={item} value={item}>{item}</option>
                    ))}
                </select>
            </div>

            <div className="booking-field">
                <label htmlFor="booking-insurance">Insurance</label>
                <select
                    id="booking-insurance"
                    value={chosenPlanId}
                    onChange={(e) => setChosenPlanId(e.target.value)}
                >
                    <option value="">Choose your insurance plan</option>
                    {plans.map((plan) => (
                        <option key={plan.id} value={plan.id}>{plan.name}</option>
                    ))}
                </select>
            </div>

            <p className="slots-title">Pick a day</p>
            {slotsError && (
                <p className="login-error" role="alert">
                    {slotsError}
                </p>
            )}
            {slotsLoading && <p>Loading…</p>}
            {!slotsLoading && !slotsError && days.length === 0 && <p>No availability</p>}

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
                    onBook={handleBooking}
                />
            )}
            {bookingMessage && (
                <p className="login-error" role="alert">
                    {bookingMessage}
                </p>
            )}
            </div>
        </div>
    )
}
export default DentistPage
