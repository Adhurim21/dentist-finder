import { type FormEvent, type KeyboardEvent, useRef, useState } from "react"
import "../App.css"
import { cities, insurancePlans, specialities } from "../data/searchOptions"

const popularSpecialities = [
    "Cleaning",
    "Orthodontics",
    "Pediatric Dentistry",
    "Implants",
    "Cosmetic Dentistry",
]

export type SearchValues = { city: string, speciality: string, insurancePlanId: string }

type SearchBarProps = {
    initialCity?: string
    initialSpeciality?: string
    initialInsuranceId?: string
    searchOnPick?: boolean      // search as soon as a suggestion is clicked
    showPopular?: boolean       // the "Popular" speciality chips under the bar
    onCityChange?: (city: string) => void   // called with a full city from the list, or "" otherwise
    onSearch: (values: SearchValues) => void
}

function SearchBar({
    initialCity = "",
    initialSpeciality = "",
    initialInsuranceId = "",
    searchOnPick = false,
    showPopular = false,
    onCityChange,
    onSearch,
}: SearchBarProps) {
    const [speciality, setSpeciality] = useState(initialSpeciality)
    const [insurance, setInsurance] = useState(
        insurancePlans.find((plan) => String(plan.id) === initialInsuranceId)?.name ?? "",
    )
    const [city, setCity] = useState(initialCity)
    const [openField, setOpenField] = useState("")
    const insuranceInput = useRef<HTMLInputElement>(null)
    const cityInput = useRef<HTMLInputElement>(null)
    const [active, setActive] = useState(-1)       // the suggestion highlighted by the arrow keys

    const filteredSpecialities = specialities.filter((item) =>
        item.toLowerCase().startsWith(speciality.toLowerCase()),
    )
    const filteredInsurances = insurancePlans.filter((item) =>
        item.name.toLowerCase().startsWith(insurance.toLowerCase()),
    )
    const filteredCities = cities.filter((item) =>
        item.toLowerCase().startsWith(city.toLowerCase()),
    )

    // The values default to what is in the boxes; a clicked suggestion passes its own value
    function search(c = city, s = speciality, i = insurance) {
        if (!c.trim()) return
        const plan = insurancePlans.find((item) => item.name.toLowerCase() === i.trim().toLowerCase())
        // A typed plan that is not on the list must not be dropped silently: ask for one from the list
        if (i.trim() && !plan) {
            insuranceInput.current?.setCustomValidity("Pick a plan from the list, or leave this empty")
            insuranceInput.current?.reportValidity()
            return
        }
        onSearch({ city: c, speciality: s, insurancePlanId: plan ? String(plan.id) : "" })
    }

    // A suggestion can be picked with the mouse or with the keyboard
    function pickCity(item: string) {
        setCity(item)
        onCityChange?.(item)
        setOpenField("")
        if (searchOnPick) search(item)
    }

    function pickInsurance(name: string) {
        insuranceInput.current?.setCustomValidity("")
        setInsurance(name)
        setOpenField("")
        if (searchOnPick) search(city, speciality, name)
    }

    function pickSpeciality(item: string) {
        setSpeciality(item)
        setOpenField("")
        if (searchOnPick) search(city, item, insurance)
    }

    // Arrow keys move through the open list, Enter picks, Escape closes
    function listKeys(e: KeyboardEvent<HTMLInputElement>, field: string, items: string[], pick: (item: string) => void) {
        const open = openField === field && items.length > 0
        if (e.key === "ArrowDown" || e.key === "ArrowUp") {
            e.preventDefault()
            if (!open) {
                setOpenField(field)
                setActive(0)
                return
            }
            const step = e.key === "ArrowDown" ? 1 : -1
            const next = active < 0 && step < 0 ? items.length - 1 : (active + step + items.length) % items.length
            setActive(next)
            document.getElementById(`${field}-option-${next}`)?.scrollIntoView({ block: "nearest" })
        } else if (e.key === "Enter" && open && items[active]) {
            e.preventDefault()          // pick the suggestion instead of submitting the form
            pick(items[active])
            setActive(-1)
        } else if (e.key === "Escape") {
            setOpenField("")
        }
    }

    // What screen readers need to follow the list
    function comboProps(field: string, count: number) {
        const open = openField === field && count > 0
        return {
            role: "combobox",
            "aria-autocomplete": "list" as const,
            "aria-expanded": open,
            "aria-controls": open ? `${field}-list` : undefined,
            "aria-activedescendant": open && active >= 0 && active < count ? `${field}-option-${active}` : undefined,
        }
    }

    // A popular speciality: search right away if a city is set, otherwise fill it in and ask for the city
    function pickPopular(item: string) {
        setSpeciality(item)
        if (city.trim()) search(city, item, insurance)
        else cityInput.current?.focus()
    }

    function handleSubmit(e: FormEvent) {
        e.preventDefault()
        search()
    }

    return (
        <>
            <form className="search-bar" onSubmit={handleSubmit}>
                <div className="search-group">
                    <label htmlFor="city">City</label>
                    <input
                        id="city"
                        ref={cityInput}
                        {...comboProps("city", filteredCities.length)}
                        onKeyDown={(e) => listKeys(e, "city", filteredCities, pickCity)}
                        autoComplete="off"
                        required
                        className="search-field"
                        value={city}
                        type="text"
                        placeholder="City or Town"
                        onFocus={() => {
                            setOpenField("city")
                            setActive(-1)
                        }}
                        onBlur={() => setOpenField("")}
                        onChange={(e) => {
                            setActive(-1)
                            setCity(e.target.value)
                            const match = cities.find((item) => item.toLowerCase() === e.target.value.trim().toLowerCase())
                            onCityChange?.(match ?? "")
                            if (e.target.value === "") {
                                setOpenField("")
                            } else {
                                setOpenField("city")
                            }
                        }}
                    />
                    {openField === "city" && filteredCities.length > 0 && (
                        <ul className="suggestions" tabIndex={-1} id="city-list" role="listbox">
                            {filteredCities.map((item, index) => (
                                <li
                                    key={item}
                                    id={`city-option-${index}`}
                                    role="option"
                                    aria-selected={index === active}
                                    onMouseDown={(e) => {
                                        e.preventDefault()          // keeps the cursor in the box
                                        pickCity(item)
                                    }}
                                >
                                    {item}
                                </li>
                            ))}
                        </ul>
                    )}
                </div>

                <div className="search-group">
                    <label htmlFor="insurance">Insurance</label>
                    <input
                        id="insurance"
                        {...comboProps("insurance", filteredInsurances.length)}
                        onKeyDown={(e) => listKeys(e, "insurance", filteredInsurances.map((item) => item.name), pickInsurance)}
                        ref={insuranceInput}
                        autoComplete="off"
                        className="search-field"
                        value={insurance}
                        type="text"
                        placeholder="Insurance Plan"
                        onFocus={() => {
                            setOpenField("insurance")
                            setActive(-1)
                        }}
                        onBlur={() => setOpenField("")}
                        onChange={(e) => {
                            setActive(-1)
                            e.target.setCustomValidity("")
                            setInsurance(e.target.value)
                            if (e.target.value === "") {
                                setOpenField("")
                            } else {
                                setOpenField("insurance")
                            }
                        }}
                    />
                    {openField === "insurance" && filteredInsurances.length > 0 && (
                        <ul className="suggestions" tabIndex={-1} id="insurance-list" role="listbox">
                            {filteredInsurances.map((item, index) => (
                                <li
                                    key={item.id}
                                    id={`insurance-option-${index}`}
                                    role="option"
                                    aria-selected={index === active}
                                    onMouseDown={(e) => {
                                        e.preventDefault()          // keeps the cursor in the box
                                        pickInsurance(item.name)
                                    }}
                                >
                                    {item.name}
                                </li>
                            ))}
                        </ul>
                    )}
                </div>

                <div className="search-group">
                    <label htmlFor="speciality">Speciality</label>
                    <input
                        id="speciality"
                        {...comboProps("speciality", filteredSpecialities.length)}
                        onKeyDown={(e) => listKeys(e, "speciality", filteredSpecialities, pickSpeciality)}
                        autoComplete="off"
                        className="search-field"
                        value={speciality}
                        type="text"
                        placeholder="Speciality"
                        onFocus={() => {
                            setOpenField("speciality")
                            setActive(-1)
                        }}
                        onBlur={() => setOpenField("")}
                        onChange={(e) => {
                            setActive(-1)
                            setSpeciality(e.target.value)
                            if (e.target.value === "") {
                                setOpenField("")
                            } else {
                                setOpenField("speciality")
                            }
                        }}
                    />
                    {openField === "speciality" && filteredSpecialities.length > 0 && (
                        <ul className="suggestions" tabIndex={-1} id="speciality-list" role="listbox">
                            {filteredSpecialities.map((item, index) => (
                                <li
                                    key={item}
                                    id={`speciality-option-${index}`}
                                    role="option"
                                    aria-selected={index === active}
                                    onMouseDown={(e) => {
                                        e.preventDefault()          // keeps the cursor in the box
                                        pickSpeciality(item)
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

            {showPopular && (
                <div className="popular-specialities">
                    <span className="popular-label">Popular:</span>
                    {popularSpecialities.map((item) => (
                        <button
                            key={item}
                            type="button"
                            className="chip"
                            onClick={() => pickPopular(item)}
                        >
                            {item}
                        </button>
                    ))}
                </div>
            )}
        </>
    )
}
export default SearchBar
