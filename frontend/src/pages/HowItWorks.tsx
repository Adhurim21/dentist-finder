import "../App.css"
import { useState } from "react"
import { Link, useNavigate } from "react-router-dom"
import { cities, insurancePlans, specialities } from "../data/searchOptions"

// Example times for step 2: the next six weekdays, with a few times each. Nothing here is a real opening.
const exampleTimes = ["9:00 AM", "10:30 AM", "1:00 PM", "3:30 PM"]

function nextWeekdays(count: number) {
    const days: Date[] = []
    const date = new Date()
    while (days.length < count) {
        date.setDate(date.getDate() + 1)
        if (date.getDay() !== 0 && date.getDay() !== 6) days.push(new Date(date))
    }
    return days
}

function formatDay(date: Date) {
    return date.toLocaleDateString("en-US", { weekday: "short", month: "short", day: "numeric" })
}

const steps = ["Search", "Pick a time", "Book"]

const ledger = [
    { name: "Insurance", text: "Search by the plan you have. Each dentist's profile lists the plans they accept." },
    { name: "Changes", text: "Change or cancel an appointment from your profile." },
]

function HowItWorks() {
    const navigate = useNavigate()
    const [step, setStep] = useState(0)
    const [days] = useState(() => nextWeekdays(6))
    const loggedIn = Boolean(localStorage.getItem("token"))
    const [city, setCity] = useState("")
    const [speciality, setSpeciality] = useState("")
    const [insurance, setInsurance] = useState("")
    const [day, setDay] = useState<Date | null>(null)            // the example day picked in step 2
    const [time, setTime] = useState("")                         // the example time picked in step 2

    function seeDentists() {
        const params = new URLSearchParams({ city })
        if (speciality) params.set("speciality", speciality)
        if (insurance) params.set("insurance", insurance)
        navigate(`/search?${params.toString()}`)
    }

    return (
        <div className="info-page">
            <section className="info-hero">
                <div className="info-intro">
                    <h1>Book a dentist in three steps</h1>
                    <p>Search, pick a time and book. It&rsquo;s free for patients.</p>
                    <div className="info-actions">
                        <Link to="/" className="btn btn-primary">
                            Find a dentist
                        </Link>
                    </div>
                </div>

                <div className="info-panel">
                    <div className="info-panel-inner">
                        <div className="profile-tabs" role="group" aria-label="The three steps">
                            {steps.map((name, index) => (
                                <button
                                    key={name}
                                    type="button"
                                    className={index === step ? "profile-tab active" : "profile-tab"}
                                    aria-pressed={index === step}
                                    onClick={() => setStep(index)}
                                >
                                    {index + 1}. {name}
                                </button>
                            ))}
                        </div>

                        <div className="hiw-body" aria-live="polite">
                            {step === 0 && (
                                <>
                                    <p>Choose a city. Add a speciality or your insurance plan if you want to narrow it down.</p>
                                    <div className="lyp-field">
                                        <span className="lyp-label" id="hiw-city-label">
                                            City
                                        </span>
                                        <div className="day-picker" role="group" aria-labelledby="hiw-city-label">
                                            {cities.map((name) => (
                                                <button
                                                    key={name}
                                                    type="button"
                                                    className={name === city ? "day-chip active" : "day-chip"}
                                                    aria-pressed={name === city}
                                                    onClick={() => setCity(name)}
                                                >
                                                    {name}
                                                </button>
                                            ))}
                                        </div>
                                    </div>
                                    <div className="lyp-row hiw-row">
                                        <div className="lyp-field">
                                            <label className="lyp-label" htmlFor="hiw-speciality">
                                                Speciality
                                            </label>
                                            <select id="hiw-speciality" value={speciality} onChange={(e) => setSpeciality(e.target.value)}>
                                                <option value="">Any</option>
                                                {specialities.map((name) => (
                                                    <option key={name} value={name}>
                                                        {name}
                                                    </option>
                                                ))}
                                            </select>
                                        </div>
                                        <div className="lyp-field">
                                            <label className="lyp-label" htmlFor="hiw-insurance">
                                                Insurance
                                            </label>
                                            <select id="hiw-insurance" value={insurance} onChange={(e) => setInsurance(e.target.value)}>
                                                <option value="">Any</option>
                                                {insurancePlans.map((plan) => (
                                                    <option key={plan.id} value={plan.id}>
                                                        {plan.name}
                                                    </option>
                                                ))}
                                            </select>
                                        </div>
                                    </div>
                                    <button type="button" className="btn btn-primary" disabled={!city} onClick={seeDentists}>
                                        {city ? `See dentists in ${city}` : "Choose a city first"}
                                    </button>
                                </>
                            )}

                            {step === 1 && (
                                <>
                                    <p>Every dentist shows the days they have open. Choose a day, then a time.</p>
                                    <div className="lyp-field">
                                        <span className="lyp-label" id="hiw-day-label">
                                            Example days
                                        </span>
                                        <div className="slot-list hiw-days" role="group" aria-labelledby="hiw-day-label">
                                            {days.map((date) => (
                                                <button
                                                    key={date.toDateString()}
                                                    type="button"
                                                    aria-pressed={date.toDateString() === day?.toDateString()}
                                                    className={date.toDateString() === day?.toDateString() ? "slot selected" : "slot"}
                                                    onClick={() => {
                                                        setDay(date)
                                                        setTime("")
                                                    }}
                                                >
                                                    {formatDay(date)}
                                                </button>
                                            ))}
                                        </div>
                                    </div>
                                    {day && (
                                        <div className="day-time-list hiw-times">
                                            {exampleTimes.map((name) => (
                                                <button
                                                    key={name}
                                                    type="button"
                                                    aria-pressed={name === time}
                                                    className={name === time ? "slot selected" : "slot"}
                                                    onClick={() => setTime(name)}
                                                >
                                                    {name}
                                                </button>
                                            ))}
                                        </div>
                                    )}
                                    <p className="hiw-note">These are examples. On a dentist&rsquo;s page you see their real open times.</p>
                                </>
                            )}

                            {step === 2 && (
                                <>
                                    <p>When you have found a time, book it in one step:</p>
                                    <ul className="hiw-list">
                                        <li>Add a note for the dentist</li>
                                        <li>Confirm instantly</li>
                                        <li>Change or cancel anytime from your profile</li>
                                    </ul>
                                    {loggedIn ? (
                                        <Link to="/" className="btn btn-primary">
                                            Find a dentist
                                        </Link>
                                    ) : (
                                        <>
                                            <p className="hiw-note">You need a patient account to book. Searching is open to everyone.</p>
                                            <Link to="/signup" className="btn btn-primary">
                                                Create a patient account
                                            </Link>
                                        </>
                                    )}
                                </>
                            )}
                        </div>
                    </div>
                </div>
            </section>

            <section className="info-ledger">
                <h2>Good to know</h2>
                <dl>
                    {ledger.map((row) => (
                        <div key={row.name} className="info-ledger-row">
                            <dt>{row.name}</dt>
                            <dd>{row.text}</dd>
                        </div>
                    ))}
                </dl>
            </section>

            <div className="dentist-cta">
                <div>
                    <h2>Ready to find a dentist?</h2>
                    <p>Search by city and see who has time this week.</p>
                </div>
                <Link to="/" className="btn btn-secondary">
                    Find a dentist
                </Link>
            </div>
        </div>
    )
}
export default HowItWorks
