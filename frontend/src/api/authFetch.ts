// fetch that adds the logged-in user's token to the request
export function authFetch(url: string, options: RequestInit = {}) {
    const token = localStorage.getItem("token")
    const headers = new Headers(options.headers)
    if (token) {
        headers.set("Authorization", `Bearer ${token}`)
    }
    return fetch(url, { ...options, headers })
}
