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

// The dentists in these cities whose first open appointment is the soonest
export async function getSoonestDentists(cities: string[], limit = 4): Promise<SoonestDentist[]> {
    const lists = await Promise.all(cities.map((city) => searchDentists(city, "", "")))
    const withOpening = await Promise.all(
        lists.flat().map(async (dentist) => {
            try {
                const days = await getOpenSlots(dentist.id)
                return { dentist, nextOpening: days[0]?.slots[0]?.startTime ?? "" }
            } catch {
                return { dentist, nextOpening: "" }
            }
        }),
    )
    return withOpening
        .filter((item) => item.nextOpening)                                   // drop dentists with no openings
        .sort((a, b) => a.nextOpening.localeCompare(b.nextOpening))           // soonest first
        .slice(0, limit)
}

export async function bookSlot(slotId: number, patientId: number, note: string, specialty = "", insurancePlan = "") {
    const params = new URLSearchParams({ patientNote: note })
    if (specialty) params.set("specialty", specialty)
    if (insurancePlan) params.set("insurancePlan", insurancePlan)
    const response = await authFetch(
        `/api/slots/${slotId}/book/${patientId}?${params}`,
        { method: "POST" },
    )
    if (!response.ok) {
        throw new Error((await response.text()) || "Booking failed, please try again")
    }
}

export async function cancelByDentist(slotId: number, dentistId: number, reason: string): Promise<void> {
    const params = new URLSearchParams({ reason })
    const response = await authFetch(`/api/slots/${slotId}/dentist-cancel/${dentistId}?${params}`, { method: "POST" })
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
    const response = await authFetch(`/api/slots/${slotId}/note/${dentistId}?${params}`, { method: "PUT" })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not save the note"))
    }
    return response.json()
}

export async function searchMyPatients(dentistId: number, searchTerm: string): Promise<Patient[]> {
    const params = new URLSearchParams({ dentistId: String(dentistId), searchTerm })
    const response = await authFetch(`/api/patients/search/name?${params}`)
    if (!response.ok) {
        throw new Error(await readError(response, "Could not load your patients"))
    }
    const data = await response.json()
    return data.content
}
