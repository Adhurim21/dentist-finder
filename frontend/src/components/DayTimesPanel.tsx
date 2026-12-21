import { useState } from "react"
import type { OpenDay, OpenSlot } from "./DentistCard"

function formatTime(dateTime: string) {
    return new Date(dateTime).toLocaleTimeString("en-US", { hour: "numeric", minute: "2-digit" })
}

function DayTimesPanel({
    day,
    onClose,
    onBook,
    bookLabel = "Book",
    initialNote = "",
}: {
    day: OpenDay
    onClose: () => void
    onBook: (slot: OpenSlot, note: string) => void
    bookLabel?: string
    initialNote?: string})
{
    const [selectedSlot, setSelectedSlot] = useState<OpenSlot | null>(null)
    const[note,setNote]=useState(initialNote)

    const dateOfSelected = new Date(day.day + "T00:00").toLocaleDateString("en-US", {
        weekday: "short",
        month: "short",
        day: "numeric",
    })

    return (
        <div className="day-time-panel-card">
            <div className="day-time-panel-header">
                <h3>{dateOfSelected}</h3>
                <button type="button" aria-label="Close times" onClick={onClose}>
                    ✕
                </button>
            </div>

            <div className="day-time-list">
                {day.slots.map((slot) => (
                    <button
                        key={slot.id}
                        type="button"
                        aria-pressed={slot.id === selectedSlot?.id}
                        className={slot.id === selectedSlot?.id ? "slot selected" : "slot"}
                        onClick={() => setSelectedSlot(slot)}
                    >
                        {formatTime(slot.startTime)}
                    </button>
                ))}
            </div>

            {selectedSlot && (
                <div className="selected-appointment">
                    <p>
                        {dateOfSelected}, {formatTime(selectedSlot.startTime)} to{" "}
                        {formatTime(selectedSlot.endTime)}
                    </p>

                    <textarea
                        className="patient-note"
                        aria-label="Note for the dentist"
                        placeholder="Any notes before the appointment"
                        rows={3}
                        maxLength={255}
                        value={note}
                        onChange={(e) => setNote(e.target.value)}
                    />
                    <button
                        type="button"
                        className="btn btn-primary"
                        onClick={() => onBook(selectedSlot,note)}
                    >
                        {bookLabel}
                    </button>


                </div>
            )}
        </div>
    )
}

export default DayTimesPanel
