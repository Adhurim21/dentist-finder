import "../App.css"
import { useState } from "react"
import { Link } from "react-router-dom"

const weekdays = [
    { value: "MONDAY", label: "Mon" },
    { value: "TUESDAY", label: "Tue" },
    { value: "WEDNESDAY", label: "Wed" },
    { value: "THURSDAY", label: "Thu" },
    { value: "FRIDAY", label: "Fri" },
    { value: "SATURDAY", label: "Sat" },
    { value: "SUNDAY", label: "Sun" },
]

const hours = Array.from({ length: 16 }, (_, i) => i + 6)       // 6 AM to 9 PM

const lengths = [30, 45, 60]                                     // the same slot lengths as the dashboard

const ledger = [
    { name: "Schedule", text: "Add slots across a date range. Choose the days and hours, set the slot length and skip days off." },
    { name: "Appointments", text: "Upcoming, completed and cancelled bookings, each in its own tab." },
    { name: "Patients", text: "The patients who have booked with you, with the status of each visit." },
    { name: "Your profile", text: "Patients see your clinic, your specialties, the insurance plans you accept and your open days." },
]

function formatHour(hour: number) {
    const suffix = hour < 12 ? "AM" : "PM"
    return `${hour % 12 === 0 ? 12 : hour % 12}:00 ${suffix}`
}

function ListYourPractice() {
    const [days, setDays] = useState(["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"])
    const [start, setStart] = useState(9)
    const [end, setEnd] = useState(17)
    const [minutes, setMinutes] = useState(45)

    // The same arithmetic as the dashboard's "Add slots" form: whole slots between the start and the end
    const perDay = end > start ? Math.floor(((end - start) * 60) / minutes) : 0
    const total = perDay * days.length
    const activeDays = weekdays.filter((day) => days.includes(day.value))

    function toggleDay(value: string) {
        setDays(days.includes(value) ? days.filter((d) => d !== value) : [...days, value])
    }

    return (
        <div className="info-page">
            <section className="info-hero">
                <div className="info-intro">
                    <h1>Publish a week of openings at once</h1>
                    <p>Choose your days and hours. Patients book the times you open.</p>
                    <div className="info-actions">
                        <Link to="/signup" state={{ role: "dentist" }} className="btn btn-primary">
                            Join as a dentist
                        </Link>
                        <Link to="/login" className="btn btn-secondary">
                            Log in
                        </Link>
                    </div>
                </div>

                <div className="info-panel">
                    <div className="info-panel-inner">
                        <h2 className="info-panel-title">Try your week</h2>

                        <div className="lyp-field">
                            <span className="lyp-label" id="lyp-days-label">
                                Days
                            </span>
                            <div className="day-picker" role="group" aria-labelledby="lyp-days-label">
                                {weekdays.map((day) => (
                                    <button
                                        key={day.value}
                                        type="button"
                                        className={days.includes(day.value) ? "day-chip active" : "day-chip"}
                                        aria-pressed={days.includes(day.value)}
                                        onClick={() => toggleDay(day.value)}
                                    >
                                        {day.label}
                                    </button>
                                ))}
                            </div>
                        </div>

                        <div className="lyp-row">
                            <div className="lyp-field">
                                <label className="lyp-label" htmlFor="lyp-start">
                                    From
                                </label>
                                <select id="lyp-start" value={start} onChange={(e) => setStart(Number(e.target.value))}>
                                    {hours.map((hour) => (
                                        <option key={hour} value={hour}>
                                            {formatHour(hour)}
                                        </option>
                                    ))}
                                </select>
                            </div>
                            <div className="lyp-field">
                                <label className="lyp-label" htmlFor="lyp-end">
                                    Until
                                </label>
                                <select id="lyp-end" value={end} onChange={(e) => setEnd(Number(e.target.value))}>
                                    {hours.map((hour) => (
                                        <option key={hour} value={hour}>
                                            {formatHour(hour)}
                                        </option>
                                    ))}
                                </select>
                            </div>
                            <div className="lyp-field">
                                <label className="lyp-label" htmlFor="lyp-length">
                                    Slot length
                                </label>
                                <select id="lyp-length" value={minutes} onChange={(e) => setMinutes(Number(e.target.value))}>
                                    {lengths.map((length) => (
                                        <option key={length} value={length}>
                                            {length} min
                                        </option>
                                    ))}
                                </select>
                            </div>
                        </div>

                        <div className="lyp-result" aria-live="polite">
                            <p className="lyp-total">
                                <strong>{total}</strong> open slots a week
                            </p>
                            <p className="lyp-note">
                                {end <= start
                                    ? "Choose an end time after the start."
                                    : days.length === 0
                                      ? "Choose at least one day."
                                      : `${perDay} a day on ${days.length} ${days.length === 1 ? "day" : "days"}. This is an example and nothing is saved.`}
                            </p>
                        </div>

                        <div className="lyp-meter" role="img" aria-label={`${total} open slots across ${days.length} days`}>
                            {activeDays.map((day) => (
                                <div key={day.value}
                                     className="lyp-meter-row">
                                    <span className="lyp-meter-day">{day.label}</span>
                                    <span className="lyp-meter-cells">
                                        {Array.from({ length: perDay }, (_, i) => (
                                            <span key={i} className="lyp-cell" />
                                        ))}
                                    </span>
                                </div>
                            ))}
                        </div>
                    </div>
                </div>
            </section>

            <section className="info-ledger">
                <h2>What you manage</h2>
                <dl>
                    {ledger.map((row) => (
                        <div key={row.name}
                             className="info-ledger-row">
                            <dt>{row.name}</dt>
                            <dd>{row.text}</dd>
                        </div>
                    ))}
                </dl>
            </section>

            <div className="dentist-cta">
                <div>
                    <h2>List your practice on DentFind</h2>
                    <p>Create a dentist account and add your first slots.</p>
                </div>
                <Link to="/signup" state={{ role: "dentist" }} className="btn btn-secondary">
                    Join as a dentist
                </Link>
            </div>
        </div>
    )
}
export default ListYourPractice
