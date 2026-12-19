import {type FormEvent, useEffect, useState} from "react";
import {getDentist, updateDentist} from "../../api/dentistApi";
import {specialities} from "../../data/searchOptions";

function DetailsTab({dentistId}: {dentistId: number}) {
    const [submitting, setSubmitting] = useState(false)
    const [error, setError] = useState("")
    const [message, setMessage] = useState("")

    const [firstName, setFirstName] = useState("")
    const [lastName, setLastName] = useState("")
    const [phone, setPhone] = useState("")
    const [city, setCity] = useState("")
    const [state, setState] = useState("")
    const [zipCode, setZipCode] = useState("")
    const [selectedSpecialties, setSelectedSpecialties] = useState<string[]>([])

    useEffect(() => {
        async function loadDentist() {
            try {
                const dentist = await getDentist(dentistId)
                setFirstName(dentist.firstName)
                setLastName(dentist.lastName)
                setPhone(dentist.phone ?? "")
                setCity(dentist.city ?? "")
                setState(dentist.state ?? "")
                setZipCode(dentist.zipCode ?? "")
                setSelectedSpecialties(dentist.specialties ?? [])
            } catch (e) {
                setError((e as Error).message)
            }
        }
        loadDentist()
    }, [dentistId])

    // Adds the speciality if it is not selected, removes it if it is
    function toggleSpecialty(specialty: string) {
        setSelectedSpecialties(
            selectedSpecialties.includes(specialty)
                ? selectedSpecialties.filter((s) => s !== specialty)
                : [...selectedSpecialties, specialty]
        )
    }

    async function handleSubmit(e: FormEvent) {
        e.preventDefault()
        if (submitting) return
        setSubmitting(true)
        setError("")
        setMessage("")

        try {
            const updated = await updateDentist(dentistId, {
                firstName,
                lastName,
                phone,
                specialties: selectedSpecialties,
                city,
                state,
                zipCode,
            })
            const user = JSON.parse(localStorage.getItem("user") ?? "{}")
            localStorage.setItem("user", JSON.stringify({...user, ...updated}))
            setMessage("Your details were saved")
        } catch (e) {
            setError((e as Error).message)
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <section className="profile-details">
            <form className="patient-edit-details" onSubmit={handleSubmit}>
                <div className="field">
                    <label htmlFor="firstName">First name</label>
                    <input id="firstName" type="text" required value={firstName} onChange={(e) => setFirstName(e.target.value)}/>
                </div>
                <div className="field">
                    <label htmlFor="lastName">Last name</label>
                    <input id="lastName" type="text" required value={lastName} onChange={(e) => setLastName(e.target.value)}/>
                </div>
                <div className="field">
                    <label htmlFor="phone">Phone</label>
                    <input id="phone" type="tel" required value={phone} onChange={(e) => setPhone(e.target.value)}/>
                </div>
                <div className="field">
                    <label htmlFor="city">City</label>
                    <input id="city" type="text" required value={city} onChange={(e) => setCity(e.target.value)}/>
                </div>
                <div className="field">
                    <label htmlFor="state">State</label>
                    <input id="state" type="text" required value={state} onChange={(e) => setState(e.target.value)}/>
                </div>
                <div className="field">
                    <label htmlFor="zipCode">Zip code</label>
                    <input id="zipCode" type="text" required value={zipCode} onChange={(e) => setZipCode(e.target.value)}/>
                </div>
                <div className="field field-wide">
                    <label>Specialties</label>
                    <div className="check-grid">
                        {specialities.map((specialty) => (
                            <label key={specialty} className="check-option">
                                <input
                                    type="checkbox"
                                    checked={selectedSpecialties.includes(specialty)}
                                    onChange={() => toggleSpecialty(specialty)}
                                />
                                {specialty}
                            </label>
                        ))}
                    </div>
                </div>

                {error && <p className="login-error" role="alert">{error}</p>}
                {message && <p role="status">{message}</p>}

                <button type="submit" disabled={submitting}>
                    {submitting ? "Saving..." : "Save"}
                </button>
            </form>
        </section>
    )
}
export default DetailsTab
