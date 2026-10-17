import { authFetch } from "./authFetch"
import { clearSession } from "../auth/logout"
import { readError } from "./readError"

export type Patient = {
    id: number
    firstName: string
    lastName: string
    email: string
    phone: string
    insurancePlanId: number | null
    insurancePlanName: string | null
}

// insurancePlanId null removes the patient's insurance plan
export type PatientUpdate = {
    firstName: string
    lastName: string
    phone: string
    insurancePlanId: number | null
}

export async function getPatient(id: number): Promise<Patient> {
    const response = await authFetch(`/api/patients/${id}`)
    if (!response.ok) {
        throw new Error(await readError(response, "Could not load your details"))
    }
    return response.json()
}

export async function updatePatient(id: number, data: PatientUpdate): Promise<Patient> {
    const response = await authFetch(`/api/patients/${id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data),
    })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not save your details"))
    }
    return response.json()
}

// Saves the new access token and email so the user stays logged in
export async function changeEmail(id: number, newEmail: string, currentPassword: string): Promise<Patient> {
    const response = await authFetch(`/api/patients/${id}/email`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ newEmail, currentPassword }),
    })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not change your email"))
    }
    const { token, ...patient } = await response.json()
    localStorage.setItem("token", token)
    const user = JSON.parse(localStorage.getItem("user") ?? "{}")
    localStorage.setItem("user", JSON.stringify({ ...user, email: patient.email }))
    return patient
}

// Other devices are logged out; this one keeps working with the new refresh token
export async function changePassword(id: number, currentPassword: string, newPassword: string) {
    const response = await authFetch(`/api/patients/${id}/password`, {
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
    const response = await authFetch(`/api/patients/delete/${id}`, {
        method: "DELETE",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ currentPassword }),
    })
    if (!response.ok) {
        throw new Error(await readError(response, "Could not delete your account"))
    }
    clearSession()
}
