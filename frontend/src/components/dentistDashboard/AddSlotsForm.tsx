import {type FormEvent, useState} from "react";
import {createSlot, type DentistSlot} from "../../api/dentistApi";

function AddSlotsForm({dentistId, onCreated}: {dentistId: number, onCreated: (slot: DentistSlot) => void}) {
    const [date, setDate] = useState("")
    const [startTime, setStartTime] = useState("")
    const [endTime, setEndTime] = useState("")
    const [submitting, setSubmitting] = useState(false)
    const [error, setError] = useState("")

    async function handleSubmit(e: FormEvent) {
        e.preventDefault()
        if (submitting) return
        setSubmitting(true)
        setError("")

        try {
            const slot = await createSlot(dentistId, `${date}T${startTime}:00`, `${date}T${endTime}:00`)
            onCreated(slot)
            setStartTime("")
            setEndTime("")
        } catch (e) {
            setError((e as Error).message)
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <form className="patient-edit-details" onSubmit={handleSubmit}>
            <div className="field">
                <label htmlFor="slotDate">Date</label>
                <input id="slotDate" type="date" required value={date} onChange={(e) => setDate(e.target.value)}/>
            </div>
            <div className="field">
                <label htmlFor="slotStart">Start time</label>
                <input id="slotStart" type="time" required value={startTime} onChange={(e) => setStartTime(e.target.value)}/>
            </div>
            <div className="field">
                <label htmlFor="slotEnd">End time</label>
                <input id="slotEnd" type="time" required value={endTime} onChange={(e) => setEndTime(e.target.value)}/>
            </div>

            {error && <p className="login-error" role="alert">{error}</p>}

            <button type="submit" disabled={submitting}>
                {submitting ? "Adding..." : "Add slot"}
            </button>
        </form>
    )
}
export default AddSlotsForm
