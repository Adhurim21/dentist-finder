import {type FormEvent, useState} from "react";
import {createSlotRange, type DentistSlot} from "../../api/dentistApi";

const WEEKDAYS = [
    {value: "MONDAY", label: "Mon"},
    {value: "TUESDAY", label: "Tue"},
    {value: "WEDNESDAY", label: "Wed"},
    {value: "THURSDAY", label: "Thu"},
    {value: "FRIDAY", label: "Fri"},
    {value: "SATURDAY", label: "Sat"},
    {value: "SUNDAY", label: "Sun"},
]

function AddSlotsForm({dentistId, onCreated}: {dentistId: number, onCreated: (slots: DentistSlot[]) => void}) {
    const [startDate, setStartDate] = useState("")
    const [endDate, setEndDate] = useState("")
    const [startTime, setStartTime] = useState("09:00")
    const [endTime, setEndTime] = useState("17:00")
    const [slotMinutes, setSlotMinutes] = useState(45)
    const [days, setDays] = useState(["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"])
    const [skipDates, setSkipDates] = useState<string[]>([])
    const [skipInput, setSkipInput] = useState("")
    const [submitting, setSubmitting] = useState(false)
    const [error, setError] = useState("")
    const [message, setMessage] = useState("")

    function toggleDay(day: string) {
        setDays(days.includes(day) ? days.filter((d) => d !== day) : [...days, day])
    }

    function addSkipDate() {
        if (skipInput && !skipDates.includes(skipInput)) {
            setSkipDates([...skipDates, skipInput].sort())
        }
        setSkipInput("")
    }

    async function handleSubmit(e: FormEvent) {
        e.preventDefault()
        if (submitting) return
        setSubmitting(true)
        setError("")
        setMessage("")

        try {
            const slots = await createSlotRange(dentistId, {
                startDate, endDate, startTime, endTime, slotMinutes, days, skipDates,
            })
            onCreated(slots)
            setMessage(slots.length === 0 ? "No new slots (all times were in the past)" : `Added ${slots.length} slots`)
        } catch (e) {
            setError((e as Error).message)
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <form className="patient-edit-details" onSubmit={handleSubmit}>
            <div className="field">
                <label htmlFor="rangeStartDate">Start date</label>
                <input id="rangeStartDate" type="date" required value={startDate} onChange={(e) => setStartDate(e.target.value)}/>
            </div>
            <div className="field">
                <label htmlFor="rangeEndDate">End date</label>
                <input id="rangeEndDate" type="date" required value={endDate} onChange={(e) => setEndDate(e.target.value)}/>
            </div>

            <div className="field field-wide">
                <label>Days</label>
                <div className="day-picker">
                    {WEEKDAYS.map((day) => (
                        <button
                            key={day.value}
                            type="button"
                            aria-pressed={days.includes(day.value)}
                            className={days.includes(day.value) ? "day-chip active" : "day-chip"}
                            onClick={() => toggleDay(day.value)}
                        >
                            {day.label}
                        </button>
                    ))}
                </div>
            </div>

            <div className="field">
                <label htmlFor="rangeStartTime">Start time</label>
                <input id="rangeStartTime" type="time" required value={startTime} onChange={(e) => setStartTime(e.target.value)}/>
            </div>
            <div className="field">
                <label htmlFor="rangeEndTime">End time</label>
                <input id="rangeEndTime" type="time" required value={endTime} onChange={(e) => setEndTime(e.target.value)}/>
            </div>
            <div className="field">
                <label htmlFor="slotLength">Slot length</label>
                <select id="slotLength" value={slotMinutes} onChange={(e) => setSlotMinutes(Number(e.target.value))}>
                    <option value={30}>30 min</option>
                    <option value={45}>45 min</option>
                    <option value={60}>60 min</option>
                </select>
            </div>

            <div className="field field-wide">
                <label htmlFor="skipDate">Days to skip (holidays, time off)</label>
                <div className="skip-row">
                    <input id="skipDate" type="date" value={skipInput} onChange={(e) => setSkipInput(e.target.value)}/>
                    <button type="button" className="btn btn-secondary" onClick={addSkipDate}>Add day off</button>
                </div>
                {skipDates.length > 0 && (
                    <div className="skip-chips">
                        {skipDates.map((d) => (
                            <span key={d} className="skip-chip">
                                {d}
                                <button type="button" aria-label={`Remove ${d}`} onClick={() => setSkipDates(skipDates.filter((x) => x !== d))}>✕</button>
                            </span>
                        ))}
                    </div>
                )}
            </div>

            {error && <p className="login-error" role="alert">{error}</p>}
            {message && <p role="status">{message}</p>}

            <button type="submit" disabled={submitting}>
                {submitting ? "Adding..." : "Add slots"}
            </button>
        </form>
    )
}
export default AddSlotsForm
