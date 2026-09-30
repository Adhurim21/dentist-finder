import { useEffect, useState } from "react"
import { useSearchParams } from "react-router-dom"
import "../App.css"

type Dentist = {
    id: number
    firstName: string
    lastName: string
    city: string
    state: string
    specialties: string[]
}

function getNext14Days() {
    const days: Date[] = []
    for (let i = 0; i < 14; i++) {
        const d = new Date()
        d.setDate(d.getDate() + i)
        days.push(d)
    }
    return days
}

function SearchPage() {
    const days = getNext14Days()
    const format = { weekday: "short", month: "short", day: "numeric" } as const
    const first = days[0].toLocaleDateString("en-US", format)
    const last = days[days.length - 1].toLocaleDateString("en-US", format)

    const [dentists, setDentists] = useState<Dentist[]>([])
    const [error, setError] = useState("")
    const [loading, setLoading] = useState(true)

    const [searchParams] = useSearchParams()
    const city = searchParams.get("city") ?? ""
    const speciality = searchParams.get("speciality") ?? ""
    const insurance = searchParams.get("insurance") ?? ""

    useEffect(() => {
        async function loadDentists() {
            setLoading(true)
            try {
                const params = new URLSearchParams()
                params.set("city", city)
                if (speciality) params.set("speciality", speciality)
                if (insurance) params.set("insurancePlanId", insurance)

                const response = await fetch(`/api/dentists/search?${params}`)

                if (!response.ok) {
                    setError("Search failed, please try again")
                    return
                }
                const data = await response.json()
                setError("")
                setDentists(data.content)
            } catch {
                setError("Something went wrong, please try again")
            } finally {
                setLoading(false)
            }
        }
        loadDentists()
    }, [city, speciality, insurance])

    if (loading) return <p>Loading...</p>
    if (error)
        return (
            <p className="login-error" role="alert">
                {error}
            </p>
        )
    if (dentists.length === 0) return <p>No dentists found</p>

    return (
        <div className="search-page">
            <h1 className="results-title">
                {dentists.length} {dentists.length === 1 ? "dentist" : "dentists"} in {city}
            </h1>
            <h2 className="results-title-second">
                Today, {first} – {last}
            </h2>

            <div className="results-list">
                {dentists.map((dent) => (
                    <article key={dent.id} className="dentist-card">
                        <div className="dentist-info">
                            <div className="dentist-header">
                                <div className="dentist-image-box">
                                    {dent.firstName[0]}
                                    {dent.lastName[0]}
                                </div>
                                <h2>
                                    Dr. {dent.firstName} {dent.lastName}
                                </h2>
                            </div>
                            <p className="dentist-location">
                                📍 {dent.city}, {dent.state}
                            </p>
                            <div className="dentist-speciality">
                                <p className="tag">{dent.specialties.join(" · ")}</p>
                            </div>
                        </div>

                        <div className="dentist-slots">
                            <p className="slots-title">Next available</p>
                            <div className="slot-list">
                                {days.map((slot) => (
                                    <button key={slot.toISOString()} type="button" className="slot">
                                        <span className="slot-date">
                                            {slot.toLocaleDateString("en-US", {
                                                weekday: "short",
                                                month: "short",
                                                day: "numeric",
                                            })}
                                        </span>
                                        <span className="slot-available">0 open</span>
                                    </button>
                                ))}
                            </div>
                        </div>
                    </article>
                ))}
            </div>
        </div>
    )
}
export default SearchPage
