import {useEffect, useState} from "react";
import {searchMyPatients} from "../../api/dentistApi";
import type {Patient} from "../../api/patientApi";
import PhoneNumber from "../PhoneNumber";

function PatientsTab({dentistId}: {dentistId: number}) {
    const [patients, setPatients] = useState<Patient[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")
    const [searchTerm, setSearchTerm] = useState("")

    useEffect(() => {
        async function loadPatients() {
            try {
                setPatients(await searchMyPatients(dentistId, searchTerm.trim()))
                setError("")
            } catch (e) {
                setError((e as Error).message)
            } finally {
                setLoading(false)
            }
        }
        loadPatients()
    }, [dentistId, searchTerm])

    return (
        <section className="profile-appointment">
            <div className="field">
                <label htmlFor="patientSearch">Search by first or last name</label>
                <input
                    id="patientSearch"
                    type="text"
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                />
            </div>

            {patients.map((patient) => (
                <article key={patient.id} className="dentist-card">
                    <div className="dentist-info">
                        <div className="dentist-header">
                            <div className="dentist-image-box">
                                {patient.firstName[0]}
                                {patient.lastName[0]}
                            </div>
                            <h2>{patient.firstName} {patient.lastName}</h2>
                        </div>
                        <p className="dentist-location">📞 <PhoneNumber phone={patient.phone} /></p>
                        <p className="dentist-location">✉️ {patient.email}</p>
                        {patient.insurancePlanName && <p>🛡️ {patient.insurancePlanName}</p>}
                    </div>
                </article>
            ))}

            {loading && <p>Loading...</p>}
            {error && <p className="login-error" role="alert">{error}</p>}
            {!loading && !error && patients.length === 0 && <p>No patients found</p>}
        </section>
    )
}
export default PatientsTab
