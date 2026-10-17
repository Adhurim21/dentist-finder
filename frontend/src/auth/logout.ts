export function clearSession() {
    localStorage.removeItem("token")
    localStorage.removeItem("refreshToken")
    localStorage.removeItem("userId")
    localStorage.removeItem("role")
    localStorage.removeItem("user")
}

export async function logout() {
    const refreshToken = localStorage.getItem("refreshToken")
    const role = localStorage.getItem("role")
    try {
        await fetch(role === "dentist" ? "/api/dentists/logout" : "/api/patients/logout", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ refreshToken }),
        })
    } catch {
        // Clear the local session even if the revoke call fails
    }
    clearSession()
}
