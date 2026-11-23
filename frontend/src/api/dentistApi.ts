import { authFetch } from "./authFetch"
import { readError } from "./readError"
import type { AppointmentStatus } from "./appointmentsApi"
import type { Dentist, OpenDay } from "../components/DentistCard"

export type DentistUpdate = {
    firstName: string
    lastName: string
    phone: string
    specialties: string[]
    city: string
    state: string
    zipCode: string
}

// A slot as the dentist sees it: the patient is null while the slot is open
export type DentistSlot = {
    id: number
    patient: {
        id: number
        firstName: string
        lastName: string
        email: string
        phone: string
    } | null
    startTime: string
    endTime: string
    status: AppointmentStatus
    patientNote: string | null
    dentistNote: string | null
}

export async function searchDentists(city: string, speciality: string, insurancePlanId: string): Promise<Dentist[]> {
    const params = new URLSearchParams()
    params.set("city", city)
    if (speciality) params.set("speciality", speciality)
    if (insurancePlanId) params.set("insurancePlanId", insurancePlanId)

    const response = await fetch(`/api/dentists/search?${params}`)
    if (!response.ok) {
        throw new Error("Search failed, please try again")
    }
    const data = await response.json()
    return data.content
}

export async function getDentist(id: number): Promise<Dentist> {
    const response = await authFetch(`/api/dentists/${id}`)
    if (!response.ok) {
        throw new Error((await response.text()) || "Could not load the dentist")
    }
    return response.json()
}

export async function updateDentist(id: number, data: DentistUpdate): Promise<Dentist> {
    const response = await authFetch(`/api/dentists/${id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
    })
    if (!response.ok) {
        throw new Error((await response.text()) || "Could not save your details")
    }
    return response.json()
}

export async function getOpenSlots(dentistId: number): Promise<OpenDay[]> {
    const response = await fetch(`/api/dentist/${dentistId}/slots/open`)
    if (!response.ok) {
        throw new Error("Could not load availability")
    }
    return response.json()
}

export async function bookSlot(slotId: number, patientId: number, note: string) {
    const response = await authFetch(
        `/api/slots/${slotId}/book/${patientId}?patientNote=${encodeURIComponent(note)}`,
        { method: "POST" },
    )
    if (!response.ok) {
        throw new Error((await response.text()) || "Booking failed, please try again")
    }
}

// date is the dentist's local day as YYYY-MM-DD
export async function getBookedSlotsOnDay(dentistId: number, date: string): Promise<DentistSlot[]> {
    const response = await authFetch(`/api/dentist/${dentistId}/slots/booked?date=${date}`)
    if (!response.ok) {
        throw new Error(await readError(response, "Could not load the appointments"))
    }
    return response.json()
}
