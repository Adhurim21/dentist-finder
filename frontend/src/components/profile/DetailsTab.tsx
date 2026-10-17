import {type FormEvent, useEffect, useState} from "react";
import {getPatient, updatePatient} from "../../api/patientApi.ts";
import {insurancePlans} from "../../data/searchOptions";

function DetailsTab({patientId}: {patientId: number}) {
    const [submitting, setSubmitting] = useState(false)
    const [error, setError] = useState("")
    const [message, setMessage] = useState("")

    const [firstName, setFirstName] = useState("")
    const [lastName, setLastName] = useState("")
    const [phone, setPhone] = useState("")
    const [insurancePlanId, setInsurancePlanId] = useState("")

    useEffect(() => {
        async function loadPatient() {
            try {
                const patient = await getPatient(patientId)
                setFirstName(patient.firstName)
                setLastName(patient.lastName)
                setPhone(patient.phone ?? "")
                setInsurancePlanId(patient.insurancePlanId ? String(patient.insurancePlanId) : "")
            } catch (e) {
                setError((e as Error).message)
            }
        }
        loadPatient()
    }, [patientId])

    async function handleSubmit(e: FormEvent) {
        e.preventDefault()
        if (submitting) return
        setSubmitting(true)
        setError("")
        setMessage("")

        try {
            const updated = await updatePatient(patientId, {
                firstName,
                lastName,
                phone,
                insurancePlanId: insurancePlanId ? Number(insurancePlanId) : null,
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
                    <input
                        id="firstName"
                        type="text"
                        required
                        value={firstName}
                        onChange={(e) => setFirstName(e.target.value)}
                    />
                </div>
                <div className="field">
                    <label htmlFor="lastName">Last name</label>
                    <input
                        id="lastName"
                        type="text"
                        required
                        value={lastName}
                        onChange={(e) => setLastName(e.target.value)}
                    />
                </div>
                <div className="field">
                    <label htmlFor="phone">Phone</label>
                    <input
                        id="phone"
                        type="tel"
                        required
                        value={phone}
                        onChange={(e) => setPhone(e.target.value)}
                    />
                </div>
                <div className="field">
                    <label htmlFor="insurance">Insurance plan</label>
                    <select
                        id="insurance"
                        value={insurancePlanId}
                        onChange={(e) => setInsurancePlanId(e.target.value)}
                    >
                        <option value="">No insurance</option>
                        {insurancePlans.map((plan) => (
                            <option key={plan.id} value={plan.id}>{plan.name}</option>
                        ))}
                    </select>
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
