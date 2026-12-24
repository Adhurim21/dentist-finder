import { useState, type FormEvent } from "react"
import "../App.css"
import { useLocation, useNavigate } from "react-router-dom"
import { signUp } from "../api/authApi"
import { insurancePlans, specialities, states } from "../data/searchOptions"

function SignUpPage() {
    const location = useLocation()
    const [role, setRole] = useState(location.state?.role === "dentist" ? "dentist" : "patient")
    const [firstName, setFirstName] = useState("")
    const [lastName, setLastName] = useState("")
    const [email, setEmail] = useState("")
    const [password, setPassword] = useState("")
    const [phone, setPhone] = useState("")
    const [error, setError] = useState("")
    const [submitting, setSubmitting] = useState(false)

    const [clinicName, setClinicName] = useState("")
    const [address, setAddress] = useState("")
    const [city, setCity] = useState("")
    const [state, setState] = useState("")
    const [zipCode, setZipCode] = useState("")
    const [selectedSpecialties, setSelectedSpecialties] = useState<string[]>([])
    const [selectedPlanIds, setSelectedPlanIds] = useState<number[]>([])

    const navigate = useNavigate()

    function handleSubmit(e: FormEvent) {
        e.preventDefault()
        if (submitting) return
        handleSignUp()
    }

    async function handleSignUp() {
        // Without a specialty the dentist would not show up when patients search by one
        if (role === "dentist" && selectedSpecialties.length === 0) {
            setError("Pick at least one specialty")
            return
        }
        setSubmitting(true)
        try {
            const requestBody =
                role === "patient"
                    ? { firstName, lastName, email, password, phone }
                    : {
                          firstName,
                          lastName,
                          email,
                          password,
                          phone,
                          clinicName,
                          address,
                          city,
                          state,
                          zipCode,
                          specialties: selectedSpecialties,
                          insurancePlanIds: selectedPlanIds,
                      }

            await signUp(role, requestBody)
            setError("")
            navigate("/")
        } catch (e) {
            setError((e as Error).message)
        } finally {
            setSubmitting(false)
        }
    }
    return (
        <div className="login-signUp-page">
            <div className="login-signUp-card">
                <h1 className="title-row">Create Account </h1>
                <div className="role-toggle">
                    <div
                        className={
                            role === "dentist" ? "role-toggle-thumb dentist" : "role-toggle-thumb"
                        }
                    ></div>
                    <button
                        type="button"
                        className={role === "patient" ? "toggle-option active" : "toggle-option"}
                        aria-pressed={role === "patient"}
                        onClick={() => setRole("patient")}
                    >
                        Patient
                    </button>
                    <button
                        type="button"
                        className={role === "dentist" ? "toggle-option active" : "toggle-option"}
                        aria-pressed={role === "dentist"}
                        onClick={() => setRole("dentist")}
                    >
                        Dentist
                    </button>
                </div>

                <form className="login-signUp-fields" onSubmit={handleSubmit}>
                    <div className="field">
                        <label htmlFor="name">Name</label>
                        <input
                            id="name"
                            type="text"
                            value={firstName}
                            onChange={(e) => setFirstName(e.target.value)}
                        />
                    </div>
                    <div className="field">
                        <label htmlFor="lastName">LastName</label>
                        <input
                            id="lastName"
                            type="text"
                            value={lastName}
                            onChange={(e) => setLastName(e.target.value)}
                        />
                    </div>
                    <div className="field">
                        <label htmlFor="email">Email</label>
                        <input
                            id="email"
                            type="email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                        />
                    </div>

                    <div className="field">
                        <label htmlFor="password">Password</label>
                        <input
                            id="password"
                            type="password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                        />
                    </div>

                    <div className="field">
                        <label htmlFor="phone">Phone</label>
                        <input
                            id="phone"
                            type="tel"
                            value={phone}
                            onChange={(e) => setPhone(e.target.value)}
                        />
                    </div>

                    {role === "dentist" && (
                        <>
                            <div className="field">
                                <label htmlFor="clinicName">Clinic Name</label>
                                <input
                                    id="clinicName"
                                    type="text"
                                    value={clinicName}
                                    onChange={(e) => setClinicName(e.target.value)}
                                />
                            </div>
                            <div className="field">
                                <label htmlFor="address">Address</label>
                                <input
                                    id="address"
                                    type="text"
                                    value={address}
                                    onChange={(e) => setAddress(e.target.value)}
                                />
                            </div>
                            <div className="field">
                                <label htmlFor="city">City</label>
                                <input
                                    id="city"
                                    type="text"
                                    value={city}
                                    onChange={(e) => setCity(e.target.value)}
                                />
                            </div>
                            <div className="field">
                                <label htmlFor="state">State</label>
                                <select id="state" value={state} onChange={(e) => setState(e.target.value)}>
                                    <option value="">Choose a state</option>
                                    {states.map((item) => (
                                        <option key={item.code} value={item.code}>{item.name}</option>
                                    ))}
                                </select>
                            </div>
                            <div className="field">
                                <label htmlFor="zipCode">Zip Code</label>
                                <input
                                    id="zipCode"
                                    type="text"
                                    value={zipCode}
                                    onChange={(e) => setZipCode(e.target.value)}
                                />
                            </div>
                            <div className="field">
                                <label>Specialties</label>
                                <div className="check-grid">
                                    {specialities.map((specialty) => (
                                        <label key={specialty} className="check-option">
                                            <input
                                                type="checkbox"
                                                checked={selectedSpecialties.includes(specialty)}
                                                onChange={() => setSelectedSpecialties(
                                                    selectedSpecialties.includes(specialty)
                                                        ? selectedSpecialties.filter((s) => s !== specialty)
                                                        : [...selectedSpecialties, specialty])}
                                            />
                                            {specialty}
                                        </label>
                                    ))}
                                </div>
                            </div>
                            <div className="field">
                                <label>Insurance plans you accept</label>
                                <div className="check-grid">
                                    {insurancePlans.map((plan) => (
                                        <label key={plan.id} className="check-option">
                                            <input
                                                type="checkbox"
                                                checked={selectedPlanIds.includes(plan.id)}
                                                onChange={() => setSelectedPlanIds(
                                                    selectedPlanIds.includes(plan.id)
                                                        ? selectedPlanIds.filter((id) => id !== plan.id)
                                                        : [...selectedPlanIds, plan.id])}
                                            />
                                            {plan.name}
                                        </label>
                                    ))}
                                </div>
                            </div>
                        </>
                    )}

                    <p className="login-signup-subtitle" onClick={() => navigate("/login")}>
                        Already have an account? Log In
                    </p>

                    {error && <p className="login-error">{error}</p>}
                    <button type="submit" className="login-signUp-submit" disabled={submitting}>
                        {submitting ? "Creating account…" : "Continue"}
                    </button>
                </form>
            </div>
        </div>
    )
}
export default SignUpPage
