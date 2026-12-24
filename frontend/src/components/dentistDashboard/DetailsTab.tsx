import {type FormEvent, useEffect, useState} from "react";
import {getDentist, getOpenSlots, updateDentist} from "../../api/dentistApi";
import {insurancePlans, specialities, states} from "../../data/searchOptions";
import DentistProfileCard from "../DentistProfileCard";
import type {Dentist} from "../DentistCard";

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
    const [selectedPlanIds, setSelectedPlanIds] = useState<number[]>([])
    const [about, setAbout] = useState("")

    const [view, setView] = useState<"edit" | "preview">("edit")
    const [saved, setSaved] = useState<Dentist | null>(null)      // the full record: clinic, address and plans are not edited here
    const [openDayCount, setOpenDayCount] = useState(0)

    useEffect(() => {
        async function loadDentist() {
            try {
                const dentist = await getDentist(dentistId)
                setSaved(dentist)
                setFirstName(dentist.firstName)
                setLastName(dentist.lastName)
                setPhone(dentist.phone ?? "")
                setCity(dentist.city ?? "")
                setState(dentist.state ?? "")
                setZipCode(dentist.zipCode ?? "")
                setSelectedSpecialties(dentist.specialties ?? [])
                setSelectedPlanIds((dentist.acceptedInsurancePlans ?? []).map((plan) => plan.id))
                setAbout(dentist.about ?? "")
            } catch (e) {
                setError((e as Error).message)
            }
        }
        loadDentist()
    }, [dentistId])

    // The preview shows how many days patients can book, same as the public page
    useEffect(() => {
        getOpenSlots(dentistId)
            .then((days) => setOpenDayCount(days.length))
            .catch(() => setOpenDayCount(0))
    }, [dentistId])

    // Adds the speciality if it is not selected, removes it if it is
    function toggleSpecialty(specialty: string) {
        setSelectedSpecialties(
            selectedSpecialties.includes(specialty)
                ? selectedSpecialties.filter((s) => s !== specialty)
                : [...selectedSpecialties, specialty]
        )
    }

    // Adds the plan if it is not selected, removes it if it is
    function togglePlan(planId: number) {
        setSelectedPlanIds(
            selectedPlanIds.includes(planId)
                ? selectedPlanIds.filter((id) => id !== planId)
                : [...selectedPlanIds, planId]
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
                insurancePlanIds: selectedPlanIds,
                about,
            })
            setSaved(updated)
            const user = JSON.parse(localStorage.getItem("user") ?? "{}")
            localStorage.setItem("user", JSON.stringify({...user, ...updated}))
            setMessage("Your details were saved")
        } catch (e) {
            setError((e as Error).message)
        } finally {
            setSubmitting(false)
        }
    }

    // What patients would see right now: the saved record with the form's values on top
    const preview: Dentist | null = saved && {
        ...saved,
        firstName,
        lastName,
        phone,
        city,
        state,
        zipCode,
        specialties: selectedSpecialties,
        acceptedInsurancePlans: insurancePlans.filter((plan) => selectedPlanIds.includes(plan.id)),
        about: about.trim(),
    }

    return (
        <section className="profile-details">
            <div className="profile-tabs" role="group" aria-label="Details view">
                <button
                    type="button"
                    className={view === "edit" ? "profile-tab active" : "profile-tab"}
                    aria-pressed={view === "edit"}
                    onClick={() => setView("edit")}
                >
                    Edit details
                </button>
                <button
                    type="button"
                    className={view === "preview" ? "profile-tab active" : "profile-tab"}
                    aria-pressed={view === "preview"}
                    onClick={() => setView("preview")}
                >
                    Preview as a patient
                </button>
            </div>

            {view === "preview" && preview && (
                <div className="details-preview">
                    <p className="details-preview-note">
                        This is how patients see your profile{openDayCount > 0 ? ` and ${openDayCount} open days to book` : ""}.
                        Changes you have not saved yet are included.
                    </p>
                    <DentistProfileCard dentist={preview} openDayCount={openDayCount} />
                    <p className="details-preview-note">
                        Your clinic name and address were set when you signed up and cannot be edited here yet.
                    </p>
                </div>
            )}

            {view === "edit" && <form className="patient-edit-details" onSubmit={handleSubmit}>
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
                    <select id="state" required value={state} onChange={(e) => setState(e.target.value)}>
                        <option value="">Choose a state</option>
                        {states.map((item) => (
                            <option key={item.code} value={item.code}>{item.name}</option>
                        ))}
                    </select>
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
                <div className="field field-wide">
                    <label>Insurance plans you accept</label>
                    <div className="check-grid">
                        {insurancePlans.map((plan) => (
                            <label key={plan.id} className="check-option">
                                <input
                                    type="checkbox"
                                    checked={selectedPlanIds.includes(plan.id)}
                                    onChange={() => togglePlan(plan.id)}
                                />
                                {plan.name}
                            </label>
                        ))}
                    </div>
                </div>
                <div className="field field-wide">
                    <label htmlFor="about">About you</label>
                    <textarea
                        id="about"
                        rows={5}
                        maxLength={1000}
                        placeholder="Tell patients about you and your practice. This shows on your public profile. Leave it empty to hide the About tab."
                        value={about}
                        onChange={(e) => setAbout(e.target.value)}
                    />
                    <small className="field-hint">{about.length} / 1000</small>
                </div>

                {error && <p className="login-error" role="alert">{error}</p>}
                {message && <p role="status">{message}</p>}

                <button type="submit" disabled={submitting}>
                    {submitting ? "Saving…" : "Save"}
                </button>
            </form>}
        </section>
    )
}
export default DetailsTab
