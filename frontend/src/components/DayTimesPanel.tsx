import { useState } from "react"
import type { OpenDay, OpenSlot } from "./DentistCard"

function formatTime(dateTime: string) {
    return new Date(dateTime).toLocaleTimeString("en-US", { hour: "numeric", minute: "2-digit" })
}

function DayTimesPanel({
    day,
    onClose,
    onBook,
}: {
    day: OpenDay
    onClose: () => void
    onBook: (slot: OpenSlot) => void
}) {
    const [selectedSlot, setSelectedSlot] = useState<OpenSlot | null>(null)

    const dateOfSelected = new Date(day.day + "T00:00").toLocaleDateString("en-US", {
        weekday: "short",
        month: "short",
        day: "numeric",
    })

    return (
        <div className="day-time-panel-card">
            <div className="day-time-panel-header">
                <h3>{dateOfSelected}</h3>
                <button type="button" onClick={onClose}>
                    ✕
                </button>
            </div>

            <div className="day-time-list">
                {day.slots.map((slot) => (
                    <button
                        key={slot.id}
                        type="button"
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
                        {dateOfSelected} · {formatTime(selectedSlot.startTime)} -{" "}
                        {formatTime(selectedSlot.endTime)}
                    </p>
                    <button
                        type="button"
                        className="btn btn-primary"
                        onClick={() => onBook(selectedSlot)}
                    >
                        Book
                    </button>
                </div>
            )}
        </div>
    )
}

export default DayTimesPanel
