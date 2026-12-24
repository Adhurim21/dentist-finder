import { authFetch } from "./authFetch"
import { clearSession } from "../auth/logout"
import { readError } from "./readError"
import type { AppointmentStatus } from "./appointmentsApi"
import type { Patient } from "./patientApi"
import type { Dentist, OpenDay } from "../components/DentistCard"

export type DentistUpdate = {
    firstName: string
    lastName: string
    phone: string
    specialties: string[]
    city: string
    state: string
    zipCode: string
    about?: string                   // the dentist's own description; an empty text clears it
    insurancePlanIds?: number[]      // the plans this dentist accepts; leave out to keep them as they are
}

// A slot as the dentist sees it: the patient is null while the slot is open
export type DentistSlot = {
    id: number
    dentist: { timeZone: string }
    patient: {
        id: number
        firstName: string
        lastName: string
        email: string
        phone: string
        insurancePlanName: string | null
    } | null
    startTime: string
    endTime: string
    status: AppointmentStatus
    patientNote: string | null
    dentistNote: string | null
    cancelledByDentist: boolean | null
    cancellationReason: string | null
    rescheduled: boolean | null
    bookedSpecialty: string | null
    bookedInsurancePlan: string | null
}

// The server sends lists a page at a time; this collects every page
async function allPages<T>(load: (page: number) => Promise<Response>, failure: string): Promise<T[]> {
    const items: T[] = []
    for (let page = 0; ; page++) {
        const response = await load(page)
        if (!response.ok) {
            throw new Error(await readError(response, failure))
        }
        const data = await response.json()
        items.push(...data.content)
        if (data.last) return items
    }
}

export async function searchDentists(city: string, speciality: string, insurancePlanId: string): Promise<Dentist[]> {
    const params = new URLSearchParams({ city, size: "100", sort: "id" })
    if (speciality) params.set("speciality", speciality)
    if (insurancePlanId) params.set("insurancePlanId", insurancePlanId)

    return allPages((page) => fetch(`/api/dentists/search?${params}&page=${page}`), "Search failed, please try again")
}

// The public profile: works without logging in, and has no email or phone
export async function getDentistProfile(id: number): Promise<Dentist> {
    const response = await authFetch(`/api/dentists/search/${id}`)
    if (!response.ok) {
        throw new Error((await response.text()) || "Could not load the dentist")
    }
    return response.json()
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

export type SoonestDentist = { dentist: Dentist; nextOpening: string }   // nextOpening = start of the first open slot

// The dentists whose first open appointment is the soonest: in one city, or everywhere if city is ""
export async function getSoonestDentists(city: string): Promise<SoonestDentist[]> {
    const params = new URLSearchParams({ city })
    const response = await fetch(`/api/dentists/search/soonest?${params}`)
    if (!response.ok) {
        throw new Error("Could not load the shortest waits")
    }
    return response.json()
}

export async function bookSlot(slotId: number, patientId: number, note: string, specialty = "", insurancePlan = "") {
    const params = new URLSearchParams({ patientNote: note })
    if (specialty) params.set("specialty", specialty)
    if (insurancePlan) params.set("insurancePlan", insurancePlan)
    const response = await authFetch(`/api/slots/${slotId}/book/${patientId}`, { method: "POST", body: params })
    if (!response.ok) {
        throw new Error((await response.text()) || "Booking failed, please try again")
    }
}

export async function cancelByDentist(slotId: number, dentistId: number, reason: string): Promise<void> {
    const params = new URLSearchParams({ reason })
    const response = await authFetch(`/api/slots/${slotId}/dentist-cancel/${dentistId}`, { method: "POST", body: params })
    if (!response.ok) {
        throw new Error((await response.text()) || "Could not cancel the appointment")
    }
}

export async function getDentistSlots(dentistId: number): Promise<DentistSlot[]> {
    const response = await authFetch(`/api/dentist/${dentistId}/slots`)
    if (!response.ok) {
        throw new Error(await readError(response, "Could not load your schedule"))
    }
    return response.json()
}

// Saves the new access token and email so the user stays logged in
export async function changeEmail(id: number, newEmail: string, currentPassword: string): Promise<Dentist> {
    const response = await authFetch(`/api/dentists/${id}/email`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ newEmail, currentPassword }),
    })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not change your email"))
    }
    const { token, ...dentist } = await response.json()
    localStorage.setItem("token", token)
    const user = JSON.parse(localStorage.getItem("user") ?? "{}")
    localStorage.setItem("user", JSON.stringify({ ...user, email: dentist.email }))
    return dentist
}

// Other devices are logged out; this one keeps working with the new refresh token
export async function changePassword(id: number, currentPassword: string, newPassword: string) {
    const response = await authFetch(`/api/dentists/${id}/password`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ currentPassword, newPassword }),
    })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not change your password"))
    }
    const { refreshToken } = await response.json()
    localStorage.setItem("refreshToken", refreshToken)
}

// Clears the local session after the account is deleted
export async function deleteAccount(id: number, currentPassword: string) {
    const response = await authFetch(`/api/dentists/delete/${id}`, {
        method: "DELETE",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ currentPassword }),
    })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not delete your account"))
    }
    clearSession()
}

export type SlotRange = {
    startDate: string
    endDate: string
    startTime: string       // "09:00"
    endTime: string         // "17:00"
    slotMinutes: number
    days: string[]          // "MONDAY" ... "FRIDAY"
    skipDates: string[]     // "2026-12-25"
}

export async function createSlotRange(dentistId: number, range: SlotRange): Promise<DentistSlot[]> {
    const response = await authFetch(`/api/dentist/${dentistId}/slots/range`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(range),
    })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not add the slots"))
    }
    return response.json()
}

export async function createSlot(dentistId: number, startTime: string, endTime: string): Promise<DentistSlot> {
    const params = new URLSearchParams({ startTime, endTime })
    const response = await authFetch(`/api/create/slot/${dentistId}?${params}`, { method: "POST" })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not add the slot"))
    }
    return response.json()
}

export async function saveDentistNote(slotId: number, dentistId: number, dentistNote: string): Promise<DentistSlot> {
    const params = new URLSearchParams({ dentistNote })
    const response = await authFetch(`/api/slots/${slotId}/note/${dentistId}`, { method: "PUT", body: params })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not save the note"))
    }
    return response.json()
}

export async function searchMyPatients(dentistId: number, searchTerm: string): Promise<Patient[]> {
    const params = new URLSearchParams({ dentistId: String(dentistId), searchTerm, size: "100" })
    return allPages((page) => authFetch(`/api/patients/search/name?${params}&page=${page}`), "Could not load your patients")
}

export async function deleteSlot(slotId: number, dentistId: number): Promise<void> {
    const response = await authFetch(`/api/slots/${slotId}/${dentistId}`, { method: "DELETE" })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not delete the slot"))
    }
}
