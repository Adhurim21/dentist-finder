import "../App.css"
import { type FormEvent, useState } from "react"
import { Link, useNavigate } from "react-router-dom"

const specialities = [
    "General Dentistry",
    "Cleaning",
    "Orthodontics",
    "Pediatric Dentistry",
    "Cosmetic Dentistry",
    "Endodontics",
    "Periodontics",
    "Oral Surgery",
    "Prosthodontics",
    "Implants",
]

const cities = [
    "Boston",
    "Chicago",
    "Dallas",
    "Denver",
    "Houston",
    "Los Angeles",
    "Miami",
    "New York",
    "San Francisco",
    "Seattle",
]

const insurancePlans = [
    "BrightSmile Basic",
    "BrightSmile Plus",
    "ClearPath Dental PPO",
    "ClearPath Dental HMO",
    "FamilyCare Dental",
    "Horizon Tooth Guard",
    "PearlShield Premier",
    "SilverCrest Dental",
    "TrueBite Essentials",
    "Unity Smile Select",
]

const popularSpecialities = [
    "Cleaning",
    "Orthodontics",
    "Pediatric Dentistry",
    "Implants",
    "Cosmetic Dentistry",
]

const steps = [
    { icon: "🔍", title: "Search", text: "Find dentists by city, speciality and insurance plan." },
    { icon: "📅", title: "Pick a time", text: "See each dentist's real open appointment slots." },
    { icon: "✅", title: "Book", text: "Choose a slot and confirm your visit in seconds." },
]
function HomePage() {
    const [speciality, setSpeciality] = useState("")
    const [insurance, setInsurance] = useState("")
    const [city, setCity] = useState("")
    const [openField, setOpenField] = useState("")

    const navigate = useNavigate()

    const filteredSpecialities = specialities.filter((item) =>
        item.toLowerCase().startsWith(speciality.toLowerCase()),
    )
    const filteredInsurances = insurancePlans.filter((item) =>
        item.toLowerCase().startsWith(insurance.toLowerCase()),
    )
    const filteredCities = cities.filter((item) =>
        item.toLowerCase().startsWith(city.toLowerCase()),
    )

    function handleSearch(e: FormEvent) {
        e.preventDefault()
        const params = new URLSearchParams()
        params.set("city", city)
        if (speciality) params.set("speciality", speciality)
        navigate(`/search?${params}`)
    }

    return (
        <>
            <div className="home-hero">
                <h1 className="title-row home-title">
                    Find a dentist who takes
                    <br /> your insurance
                </h1>
                <div className="sub-title">Search by location, speciality, and insurance plan.</div>

                <form className="search-bar" onSubmit={handleSearch}>
                    <div className="search-group">
                        <label htmlFor="city">Search city</label>
                        <input
                            id="city"
                            autoComplete="off"
                            required
                            className="search-field"
                            value={city}
                            type="text"
                            placeholder="City or Town"
                            onFocus={() => setOpenField("city")}
                            onBlur={() => setOpenField("")}
                            onChange={(e) => {
                                setCity(e.target.value)
                                if (e.target.value === "") {
                                    setOpenField("")
                                } else {
                                    setOpenField("city")
                                }
                            }}
                        />
                        {openField === "city" && filteredCities.length > 0 && (
                            <ul className="suggestions">
                                {filteredCities.map((item) => (
                                    <li
                                        key={item}
                                        onMouseDown={() => {
                                            setCity(item)
                                            setOpenField("")
                                        }}
                                    >
                                        {item}
                                    </li>
                                ))}
                            </ul>
                        )}
                    </div>

                    <div className="search-group">
                        <label htmlFor="insurance">Search insurance</label>
                        <input
                            id="insurance"
                            autoComplete="off"
                            className="search-field"
                            value={insurance}
                            type="text"
                            placeholder="Insurance Plan"
                            onFocus={() => setOpenField("insurance")}
                            onBlur={() => setOpenField("")}
                            onChange={(e) => {
                                setInsurance(e.target.value)
                                if (e.target.value === "") {
                                    setOpenField("")
                                } else {
                                    setOpenField("insurance")
                                }
                            }}
                        />
                        {openField === "insurance" && filteredInsurances.length > 0 && (
                            <ul className="suggestions">
                                {filteredInsurances.map((item) => (
                                    <li
                                        key={item}
                                        onMouseDown={() => {
                                            setInsurance(item)
                                            setOpenField("")
                                        }}
                                    >
                                        {item}
                                    </li>
                                ))}
                            </ul>
                        )}
                    </div>

                    <div className="search-group">
                        <label htmlFor="speciality">Search speciality</label>
                        <input
                            id="speciality"
                            autoComplete="off"
                            className="search-field"
                            value={speciality}
                            type="text"
                            placeholder="Speciality"
                            onFocus={() => setOpenField("speciality")}
                            onBlur={() => setOpenField("")}
                            onChange={(e) => {
                                setSpeciality(e.target.value)
                                if (e.target.value === "") {
                                    setOpenField("")
                                } else {
                                    setOpenField("speciality")
                                }
                            }}
                        />
                        {openField === "speciality" && filteredSpecialities.length > 0 && (
                            <ul className="suggestions">
                                {filteredSpecialities.map((item) => (
                                    <li
                                        key={item}
                                        onMouseDown={() => {
                                            setSpeciality(item)
                                            setOpenField("")
                                        }}
                                    >
                                        {item}
                                    </li>
                                ))}
                            </ul>
                        )}
                    </div>

                    <button type="submit" className="btn btn-primary">
                        Search
                    </button>
                </form>

                <div className="popular-specialities">
                    <span className="popular-label">Popular:</span>
                    {popularSpecialities.map((item) => (
                        <button
                            key={item}
                            type="button"
                            className="chip"
                            onClick={() => setSpeciality(item)}
                        >
                            {item}
                        </button>
                    ))}
                </div>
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
