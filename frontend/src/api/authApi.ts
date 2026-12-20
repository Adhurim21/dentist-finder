import { readError } from "./readError"

// Saves the tokens, id, role and profile so the rest of the app can read them
function saveSession(role: string, response: { id: number, token: string, refreshToken: string }) {
    const { token, refreshToken, ...user } = response
    localStorage.setItem("token", token)
    localStorage.setItem("refreshToken", refreshToken)
    localStorage.setItem("userId", String(response.id))
    localStorage.setItem("role", role)
    localStorage.setItem("user", JSON.stringify(user))
}

async function postAuth(url: string, body: object, fallback: string) {
    let response: Response
    try {
        response = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body),
        })
    } catch {
        throw new Error("Something went wrong, please try again")
    }
    if (!response.ok) {
        throw new Error(await readError(response, fallback))
    }
    return response.json()
}

export async function login(role: string, email: string, password: string) {
    const url = role === "patient" ? "/api/patients/login" : "/api/dentists/login"
    saveSession(role, await postAuth(url, { email, password }, "Login failed, please try again"))
}

export async function signUp(role: string, body: object) {
    const url = role === "patient" ? "/api/patients/register" : "/api/dentists/register"
    saveSession(role, await postAuth(url, body, "Sign up failed, please try again"))
}
