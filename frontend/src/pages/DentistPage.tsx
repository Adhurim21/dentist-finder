import { useEffect, useState } from "react"
import { useNavigate, useParams } from "react-router-dom"
import DayTimesPanel from "../components/DayTimesPanel"
import type { Dentist, OpenDay, OpenSlot } from "../components/DentistCard"
import { getDentist, getOpenSlots } from "../api/dentistApi"

const tabs = ["Highlights", "About", "Insurance", "Location"] as const

function DentistPage() {
    const [tab, setTab] = useState<(typeof tabs)[number]>("Highlights")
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
                const data = await getDentist(Number(id))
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

    if (loading) return <p>Loading...</p>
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
            <div className="dentist-profile-left profile-card">
                <div className="profile-header">
                    <div className="dentist-image-box profile-avatar">
                        {dentist.firstName[0]}
                        {dentist.lastName[0]}
                    </div>
                    <div>
                        <h1 className="profile-name">
                            Dr. {dentist.firstName} {dentist.lastName}
                        </h1>
                        <p className="dentist-location">🏥 {dentist.clinicName}</p>
                        <p className="dentist-location">
                            📍 {dentist.city}, {dentist.state}
                        </p>
                    </div>
                </div>

                <div className="profile-tabs">
                    {tabs.map((name) => (
                        <button
                            key={name}
                            type="button"
                            className={name === tab ? "profile-tab active" : "profile-tab"}
                            onClick={() => setTab(name)}
                        >
                            {name}
                        </button>
                    ))}
                </div>

                <div className="profile-tab-body">
                    {tab === "Highlights" && (
                        <>
                            <h3 className="profile-section-title">🦷 What Dr. {dentist.lastName} treats</h3>
                            <div className="profile-chips">
                                {dentist.specialties.map((item) => (
                                    <span key={item} className="profile-chip">{item}</span>
                                ))}
                            </div>
                            <ul className="profile-facts">
                                <li>✅ Accepts {plans.length} insurance {plans.length === 1 ? "plan" : "plans"}</li>
                                <li>
                                    {days.length > 0
                                        ? `📅 Open appointments on ${days.length} upcoming days`
                                        : "📅 No open appointments right now, check back soon"}
                                </li>
                                <li>🆓 Booking online is free, with no account fees</li>
                                <li>⚡ Pick a time in under a minute</li>
                                <li>📍 Located in {dentist.city}, {dentist.state}</li>
                            </ul>
                        </>
                    )}
                    {tab === "About" && (
                        <>
                            <h3 className="profile-section-title">👋 Meet Dr. {dentist.firstName} {dentist.lastName}</h3>
                            <p>
                                Dr. {dentist.lastName} sees patients at {dentist.clinicName} in {dentist.city},
                                {" "}{dentist.state}. The practice focuses on {dentist.specialties.slice(0, 3).join(", ").toLowerCase()}
                                {dentist.specialties.length > 3 ? " and more" : ""}.
                            </p>
                            <p>
                                🙂 Every visit starts with a friendly conversation about what you need, so you
                                always know what to expect before treatment begins.
                            </p>
                            <p>
                                💬 Add a note when you book to tell the dentist about anything they should know,
                                such as pain, allergies or questions.
                            </p>
                        </>
                    )}
                    {tab === "Insurance" && (
                        <>
                            <h3 className="profile-section-title">🛡️ Accepted insurance plans</h3>
                            {plans.length > 0 ? (
                                <div className="profile-chips">
                                    {plans.map((plan) => (
                                        <span key={plan.id} className="profile-chip">💳 {plan.name}</span>
                                    ))}
                                </div>
                            ) : (
                                <p>No insurance plans listed yet. Contact the clinic to ask about coverage.</p>
                            )}
                            <p className="profile-note">
                                ℹ️ Coverage depends on your plan, so confirm the details with your insurer.
                            </p>
                        </>
                    )}
                    {tab === "Location" && (
                        <>
                            <h3 className="profile-section-title">📍 Find the clinic</h3>
                            <ul className="profile-facts">
                                <li>🏥 {dentist.clinicName}</li>
                                <li>🛣️ {dentist.address}</li>
                                <li>
                                    🏙️ {dentist.city}, {dentist.state} {dentist.zipCode}
                                </li>
                            </ul>
                            <p className="profile-note">
                                🚗 Arrive about 10 minutes early for your first visit.
                            </p>
                        </>
                    )}
                </div>
            </div>

            <div className="dentist-profile-right profile-card">
            <h2 className="booking-title">📅 Book an appointment for free</h2>

            <div className="booking-field">
                <label htmlFor="booking-specialty">🦷 Specialty</label>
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
                <label htmlFor="booking-insurance">🛡️ Insurance</label>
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

            <p className="slots-title">⏰ Pick a day</p>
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
