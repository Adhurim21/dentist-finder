import "../App.css"
import { useEffect, useState } from "react"
import { Link, Navigate, useNavigate } from "react-router-dom"
import SearchBar, { type SearchValues } from "../components/SearchBar"
import { getSoonestDentists, type SoonestDentist } from "../api/dentistApi"
import { cities } from "../data/searchOptions"

const steps = [
    { icon: "🔍", title: "Search", text: "Find dentists by city, speciality and insurance plan." },
    { icon: "📅", title: "Pick a time", text: "See each dentist's real open appointment slots." },
    { icon: "✅", title: "Book", text: "Choose a slot and confirm your visit in seconds." },
]
function HomePage() {
    const navigate = useNavigate()
    const [city, setCity] = useState("")                  // the city picked in the search bar, "" if none yet
    const [soonest, setSoonest] = useState<SoonestDentist[]>([])

    // The four dentists with the shortest wait: in the chosen city, or across all cities
    useEffect(() => {
        let cancelled = false
        getSoonestDentists(city ? [city] : cities)
            .then((result) => {
                if (!cancelled) setSoonest(result)
            })
            .catch(() => {
                if (!cancelled) setSoonest([])          // the section just does not show
            })
        return () => {
            cancelled = true                             // a newer city replaced this request
        }
    }, [city])

    function handleSearch({ city, speciality, insurancePlanId }: SearchValues) {
        const params = new URLSearchParams()
        params.set("city", city)
        if (speciality) params.set("speciality", speciality)
        if (insurancePlanId) params.set("insurance", insurancePlanId)
        navigate(`/search?${params}`)
    }

    if (localStorage.getItem("role") === "dentist") {
        return <Navigate to="/dentist-dashboard" replace />
    }

    return (
        <>
            <div className="home-hero">
                <h1 className="title-row home-title">
                    Find a dentist who takes
                    <br /> your insurance
                </h1>
                <div className="sub-title">Search by location, speciality, and insurance plan.</div>

                <SearchBar showPopular onSearch={handleSearch} onCityChange={setCity} />
            </div>

            <section className="how-it-works">
                <h2 className="section-title">How it works</h2>
                <div className="steps">
                    {steps.map((step) => (
                        <div key={step.title} className="step-card">
                            <div className="step-icon">{step.icon}</div>
                            <h3>{step.title}</h3>
                            <p>{step.text}</p>
                        </div>
                    ))}
                </div>
            </section>

            {soonest.length > 0 && (
                <section className="top-dentists">
                    <h2 className="section-title">⏱️ Shortest wait {city ? `in ${city}` : "near you"}</h2>
                    <div className="top-dentist-list">
                        {soonest.map(({ dentist, nextOpening }) => (
                            <article key={dentist.id} className="top-dentist-card">
                                <div className="dentist-image-box">
                                    {dentist.firstName[0]}
                                    {dentist.lastName[0]}
                                </div>
                                <h3>
                                    <Link to={`/dentist/${dentist.id}`} className="dentist-name-link">
                                        Dr. {dentist.firstName} {dentist.lastName}
                                    </Link>
                                </h3>
                                <p className="dentist-location">🏥 {dentist.clinicName}</p>
                                <p className="dentist-location">
                                    📍 {dentist.city}, {dentist.state}
                                </p>
                                <p className="tag">{dentist.specialties[0]}</p>
                                <p className="top-dentist-rating">
                                    ⏱️ Next:{" "}
                                    {new Date(nextOpening).toLocaleString("en-US", {
                                        weekday: "short",
                                        month: "short",
                                        day: "numeric",
                                        hour: "numeric",
                                        minute: "2-digit",
                                    })}
                                </p>
                            </article>
                        ))}
                    </div>
                </section>
            )}

            <div className="dentist-cta">
                <div>
                    <h2>Are you a dentist?</h2>
                    <p>Join DentFind and let new patients find you.</p>
                </div>
                <Link to="/signup" state={{ role: "dentist" }} className="btn btn-secondary">
                    Join as a dentist
                </Link>
            </div>
        </>
    )
}
export default HomePage
