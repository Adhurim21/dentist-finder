import { clearSession } from "../auth/logout"

// Access tokens are short-lived. When one has expired the server answers 401 and we swap
// the refresh token for a new access token, then repeat the request once.
let refreshing: Promise<boolean> | null = null      // shared, so parallel requests refresh only once

async function refreshAccessToken(): Promise<boolean> {
    const refreshToken = localStorage.getItem("refreshToken")
    if (!refreshToken) return false
    const role = localStorage.getItem("role")
    try {
        const response = await fetch(role === "dentist" ? "/api/dentists/refresh" : "/api/patients/refresh", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ refreshToken }),
        })
        if (!response.ok) return false
        const { accessToken } = await response.json()
        localStorage.setItem("token", accessToken)
        return true
    } catch {
        return false
    }
}

// fetch that adds the logged-in user's token to the request
export async function authFetch(url: string, options: RequestInit = {}) {
    function send() {
        const token = localStorage.getItem("token")
        const headers = new Headers(options.headers)
        if (token) {
            headers.set("Authorization", `Bearer ${token}`)
        }
        return fetch(url, { ...options, headers })
    }

    const response = await send()
    if (response.status !== 401 || !localStorage.getItem("token")) {
        return response
    }

    refreshing ??= refreshAccessToken().finally(() => {
        refreshing = null
    })
    if (await refreshing) {
        return send()
    }

    // The refresh token is gone or expired too: the session is over
    clearSession()
    window.location.assign("/login")
    return response
}
