import { authFetch } from "./authFetch"
import { readError } from "./readError"

export type AppointmentStatus = "OPEN" | "BOOKED" | "CANCELLED" | "COMPLETED"

export type Appointment = {
    id: number
    dentist: {
        id: number
        firstName: string
        lastName: string
        clinicName: string
        address: string
        city: string
        state: string
        phone:string
    }
    startTime: string
    endTime: string
    status: AppointmentStatus
    patientNote: string | null
    dentistNote: string | null
    cancelledByDentist: boolean | null
    cancellationReason: string | null
    rescheduled: boolean | null
}

export async function getMyAppointments(patientId: number): Promise<Appointment[]> {
    const response = await authFetch(`/api/patient/${patientId}/slots`)
    if (!response.ok) {
        throw new Error(await readError(response, "Could not load your appointments"))
    }
    return response.json()
}

export async function cancelAppointment(slotId: number, patientId: number, reason: string): Promise<Appointment> {
    const params = new URLSearchParams({ reason })
    const response = await authFetch(`/api/slots/${slotId}/cancel/${patientId}`, {
        method: "POST",
        body: params,
    })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not cancel the appointment"))
    }
    return response.json()
}

// Cancels the current slot and books the new one, keeping the note
export async function rescheduleAppointment(
    currentSlotId: number,
    newSlotId: number,
    patientId: number,
    patientNote: string,
): Promise<Appointment> {
    const params = new URLSearchParams({
        newSlotId: String(newSlotId),
        patientId: String(patientId),
        patientNote,
    })
    const response = await authFetch(`/api/slots/${currentSlotId}/reschedule`, {
        method: "POST",
        body: params,
    })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not reschedule the appointment"))
    }
    return response.json()
}

export async function updateAppointmentNote(slotId: number, patientId: number, patientNote: string): Promise<Appointment> {
    const params = new URLSearchParams({ patientNote })
    const response = await authFetch(`/api/slots/${slotId}/note/${patientId}`, {
        method: "POST",
        body: params,
    })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not save the note"))
    }
    return response.json()
}
