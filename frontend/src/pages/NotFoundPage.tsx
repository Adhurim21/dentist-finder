import "../App.css"
import { Link, useNavigate } from "react-router-dom"
import SearchBar, { type SearchValues } from "../components/SearchBar"

// Shown for any address that matches no route
function NotFoundPage() {
    const navigate = useNavigate()

    function handleSearch({ city, speciality, insurancePlanId }: SearchValues) {
        const params = new URLSearchParams()
        params.set("city", city)
        if (speciality) params.set("speciality", speciality)
        if (insurancePlanId) params.set("insurance", insurancePlanId)
        navigate(`/search?${params}`)
    }

    return (
        <div className="home-hero">
            <h1 className="title-row home-title">Page not found</h1>
            <div className="sub-title">This page doesn’t exist, but you can still find a dentist.</div>

            <SearchBar onSearch={handleSearch} />

            <Link to="/" className="btn btn-secondary not-found-home">
                Back to home
            </Link>
        </div>
    )
}

export default NotFoundPage
