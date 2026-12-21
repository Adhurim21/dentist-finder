import {useEffect, useState} from "react";
import {getDentistSlots, searchMyPatients, type DentistSlot} from "../../api/dentistApi";
import type {Patient} from "../../api/patientApi";
import PhoneNumber from "../PhoneNumber";

const visitLabel: Record<string, string> = {BOOKED: "Upcoming", COMPLETED: "Completed", OPEN: "Open"}

function PatientsTab({dentistId}: {dentistId: number}) {
    const [patients, setPatients] = useState<Patient[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")
    const [searchTerm, setSearchTerm] = useState("")
    const [slots, setSlots] = useState<DentistSlot[]>([])
    const [pickedVisit, setPickedVisit] = useState<Record<number, number>>({})  // patientId -> slotId

    useEffect(() => {
        getDentistSlots(dentistId).then(setSlots).catch((e) => setError((e as Error).message))
    }, [dentistId])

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

    function visitsOf(patientId: number) {
        return slots
            .filter((s) => s.patient?.id === patientId && s.status !== "CANCELLED")
            .sort((a, b) => b.startTime.localeCompare(a.startTime))   // newest first
    }

    return (
        <section className="profile-appointment">
            <div className="patient-search">
                <input
                    id="patientSearch"
                    type="search"
                    placeholder="Search patients by first or last name"
                    aria-label="Search patients by first or last name"
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                />
            </div>



            {patients.map((patient) => {
                const visits = visitsOf(patient.id)
                const visit = visits.find((v) => v.id === pickedVisit[patient.id]) ?? visits[0]
                return (
                <article key={patient.id} className="dentist-card">
                    <div className="dentist-info">
                        {visit && (
                            <div className="visit-row">
                                <label htmlFor={`visit-${patient.id}`}>Visit</label>
                                <select
                                    id={`visit-${patient.id}`}
                                    value={visit.id}
                                    onChange={(e) => setPickedVisit({...pickedVisit, [patient.id]: Number(e.target.value)})}
                                >
                                    {visits.map((v) => (
                                        <option key={v.id} value={v.id}>
                                            {new Date(v.startTime).toLocaleDateString()}, {visitLabel[v.status] ?? v.status}
                                        </option>
                                    ))}
                                </select>
                            </div>
                        )}
                        <div className="dentist-header">
                            <h2>{patient.firstName} {patient.lastName}</h2>
                        </div>
                        <div className="patient-info-row">
                            <span><PhoneNumber phone={patient.phone} /></span>
                            <span>{patient.email}</span>
                            {patient.insurancePlanName && <span>{patient.insurancePlanName}</span>}
                        </div>

                        {visit && (
                            <div className="patient-notes">
                                <p>Patient note: {visit.patientNote || "none"}</p>
                                <p>Your note: {visit.dentistNote || "none"}</p>
                            </div>
                        )}
                    </div>
                </article>
                )
            })}

            {loading && <p>Loading…</p>}
            {error && <p className="login-error" role="alert">{error}</p>}
            {!loading && !error && patients.length === 0 && <p>No patients found</p>}
        </section>
    )
}
export default PatientsTab
