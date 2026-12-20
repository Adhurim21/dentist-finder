import { useEffect, useState } from "react"
import { useSearchParams } from "react-router-dom"
import "../App.css"
import DentistCard, { type Dentist, type OpenDay } from "../components/DentistCard"
import SearchBar, { type SearchValues } from "../components/SearchBar"
import { getOpenSlots, searchDentists } from "../api/dentistApi"

type Filters = {
    date: string                    // "" means any day, otherwise "2026-12-22"
    onlyToday: boolean
    onlyOpen: boolean               // only dentists with at least one opening
    sort: "soonest" | "mostOpen"
}

const defaultFilters: Filters = { date: "", onlyToday: false, onlyOpen: false, sort: "soonest" }

const openCount = (days: OpenDay[]) => days.reduce((total, day) => total + day.slots.length, 0)

// One place for every filter rule and the sort order
function applyFilters(dentists: Dentist[], openDays: Record<number, OpenDay[]>, filters: Filters) {
    const today = new Date().toLocaleDateString("en-CA")
    const daysOf = (dentist: Dentist) => openDays[dentist.id] ?? []

    return dentists
        .filter((dentist) => {
            const days = daysOf(dentist)
            if (filters.onlyOpen && days.length === 0) return false
            if (filters.onlyToday && !days.some((day) => day.day === today)) return false
            if (filters.date && !days.some((day) => day.day === filters.date)) return false
            return true
        })
        .sort((a, b) => {
            if (filters.sort === "mostOpen") return openCount(daysOf(b)) - openCount(daysOf(a))
            // soonest: earliest open day first, dentists with none go last
            return (daysOf(a)[0]?.day ?? "9999").localeCompare(daysOf(b)[0]?.day ?? "9999")
        })
}

function SearchPage() {
    const [dentists, setDentists] = useState<Dentist[]>([])
    const [openDays, setOpenDays] = useState<Record<number, OpenDay[]>>({})
    const [filters, setFilters] = useState<Filters>(defaultFilters)
    const [error, setError] = useState("")
    const [loading, setLoading] = useState(true)

    const [searchParams, setSearchParams] = useSearchParams()
    const city = searchParams.get("city") ?? ""
    const speciality = searchParams.get("speciality") ?? ""
    const insurance = searchParams.get("insurance") ?? ""

    useEffect(() => {
        async function loadDentists() {
            setLoading(true)
            try {
                const data = await searchDentists(city, speciality, insurance)
                // Every dentist's open days are loaded together, so the filters and the cards share them
                const entries = await Promise.all(
                    data.map(async (dentist) => {
                        try {
                            return [dentist.id, await getOpenSlots(dentist.id)] as const
                        } catch {
                            return [dentist.id, [] as OpenDay[]] as const   // one failing dentist does not break the page
                        }
                    }),
                )
                setError("")
                setOpenDays(Object.fromEntries(entries))
                setDentists(data)
            } catch (e) {
                setError((e as Error).message)
            } finally {
                setLoading(false)
            }
        }
        loadDentists()
    }, [city, speciality, insurance])

    const shown = applyFilters(dentists, openDays, filters)

    // The cards show only the day that was asked for, if any
    function daysFor(dentist: Dentist) {
        const today = new Date().toLocaleDateString("en-CA")
        return (openDays[dentist.id] ?? []).filter(
            (day) => (!filters.date || day.day === filters.date) && (!filters.onlyToday || day.day === today),
        )
    }

    // Stays on this page: changing the address updates the results below
    function handleSearch(values: SearchValues) {
        const params = new URLSearchParams()
        params.set("city", values.city)
        if (values.speciality) params.set("speciality", values.speciality)
        if (values.insurancePlanId) params.set("insurance", values.insurancePlanId)
        setSearchParams(params)
    }

    return (
        <div className="search-page">
            {/* The key resets the boxes when the address changes, for example with the back button */}
            <SearchBar
                key={searchParams.toString()}
                initialCity={city}
                initialSpeciality={speciality}
                initialInsuranceId={insurance}
                searchOnPick
                onSearch={handleSearch}
            />

            <div className="search-layout">
                <div className="search-side">
                <aside className="filter-panel profile-card">
                    <div className="filter-header">
                        <h2 className="filter-title">🔎 Filters</h2>
                        <button type="button" className="filter-clear" onClick={() => setFilters(defaultFilters)}>
                            Clear all
                        </button>
                    </div>
                    <p className="filter-intro">Narrow down by when you want to be seen.</p>

                    <section className="filter-section">
                        <h3 className="filter-heading">📅 Date</h3>
                        <input
                            id="filter-date"
                            type="date"
                            className="filter-date"
                            min={new Date().toLocaleDateString("en-CA")}
                            value={filters.date}
                            onChange={(e) => setFilters({ ...filters, date: e.target.value })}
                        />
                        <p className="filter-hint">Pick a day to see only dentists with openings then.</p>
                    </section>

                    <section className="filter-section">
                        <h3 className="filter-heading">⏰ Available today</h3>
                        <label className="filter-option">
                            <input
                                type="checkbox"
                                checked={filters.onlyToday}
                                onChange={(e) => setFilters({ ...filters, onlyToday: e.target.checked })}
                            />{" "}
                            Today's available slots
                        </label>
                    </section>

                    <section className="filter-section">
                        <h3 className="filter-heading">⚡ Sort by</h3>
                        <label className="filter-option">
                            <input
                                type="radio"
                                name="sort"
                                checked={filters.sort === "soonest"}
                                onChange={() => setFilters({ ...filters, sort: "soonest" })}
                            />{" "}
                            Soonest available
                        </label>
                        <label className="filter-option">
                            <input
                                type="radio"
                                name="sort"
                                checked={filters.sort === "mostOpen"}
                                onChange={() => setFilters({ ...filters, sort: "mostOpen" })}
                            />{" "}
                            Most open times
                        </label>
                    </section>

                    <section className="filter-section">
                        <h3 className="filter-heading">✅ Availability</h3>
                        <label className="filter-option">
                            <input
                                type="checkbox"
                                checked={filters.onlyOpen}
                                onChange={(e) => setFilters({ ...filters, onlyOpen: e.target.checked })}
                            />{" "}
                            Only dentists with open appointments
                        </label>
                    </section>

                </aside>

                <div className="free-box">
                    <div className="free-icon">💡</div>
                    <h3 className="free-title">Booking is free</h3>
                    <p className="free-text">No fees, no hidden costs. Book your visit in under a minute.</p>
                    <ul className="free-list">
                        <li>🗓️ Pick a day and time that suits you</li>
                        <li>📝 Add a note for the dentist</li>
                        <li>✅ Confirm instantly</li>
                        <li>🔁 Change or cancel anytime from your profile</li>
                    </ul>
                </div>
                </div>

                <div className="search-results">
            {loading && <p>Loading...</p>}
            {error && (
                <p className="login-error" role="alert">
                    {error}
                </p>
            )}
            {!loading && !error && dentists.length === 0 && <p>No dentists found</p>}
            {!loading && !error && dentists.length > 0 && shown.length === 0 && (
                <p>No dentists match these filters. Try another date or clear them.</p>
            )}

            {!loading && !error && shown.length > 0 && (
                <>
                    <h1 className="results-title">
                        {shown.length} {shown.length === 1 ? "dentist" : "dentists"} in {city}
                    </h1>

                    <div className="results-list">
                        {shown.map((dentist) => (
                            <DentistCard key={dentist.id} dentist={dentist} days={daysFor(dentist)} />
                        ))}
                    </div>
                </>
            )}
                </div>
            </div>
        </div>
    )
}
export default SearchPage
