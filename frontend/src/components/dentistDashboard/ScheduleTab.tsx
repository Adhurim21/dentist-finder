import {useEffect, useState} from "react";
import {type DentistSlot, getDentistSlots} from "../../api/dentistApi";
import AddSlotsForm from "./AddSlotsForm";

function ScheduleTab({dentistId}: {dentistId: number}) {
    const [slots, setSlots] = useState<DentistSlot[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState("")

    useEffect(() => {
        async function loadSlots() {
            try {
                setSlots(await getDentistSlots(dentistId))
                setError("")
            } catch (e) {
                setError((e as Error).message)
            } finally {
                setLoading(false)
            }
        }
        loadSlots()
    }, [dentistId])


    return (
        <section className="profile-dashboard">
            {error && <p className="login-error" role="alert">{error}</p>}

            <div className="dashboard-cards">
                <div className="dashboard-card">
                    <div className="dashboard-card-header">
                        <h2>Add Slots Available</h2>
                    </div>
                    <AddSlotsForm dentistId={dentistId} onCreated={(newSlots) => setSlots([...slots, ...newSlots])}/>
                </div>
            </div>
        </section>
    )
}
export default ScheduleTab
