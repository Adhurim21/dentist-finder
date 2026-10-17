// The backend sends plain text, or a JSON map of field errors for validation failures
export async function readError(response: Response, fallback: string) {
    const text = await response.text()
    if (!text.trim()) return fallback
    try {
        const body = JSON.parse(text)
        if (body && typeof body === "object") return Object.values(body).join(". ")
        return String(body)
    } catch {
        return text
    }
}
