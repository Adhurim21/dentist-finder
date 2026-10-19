import { useEffect, useState } from "react"
import { useParams } from "react-router-dom"
import DentistCard, { type Dentist } from "../components/DentistCard"
import { getDentist } from "../api/dentistApi"

function DentistPage() {
    const { id } = useParams()
    const [dentist, setDentist] = useState<Dentist | null>(null)
    const [error, setError] = useState("")
    const [loading, setLoading] = useState(true)

    useEffect(() => {
        async function loadDentist() {
            setLoading(true)
            try {
                const data = await getDentist(Number(id))
                setDentist(data)
                setError("")
            } catch (e) {
                setError((e as Error).message)
            } finally {
                setLoading(false)
            }
        }
        loadDentist()
    }, [id])

    if (loading) return <p>Loading...</p>
    if (error)
        return (
            <p className="login-error" role="alert">
                {error}
            </p>
        )
    if (!dentist) return <p>Dentist not found</p>

    return (
        <div className="search-page">
            <DentistCard dentist={dentist} />
        </div>
    )
}
export default DentistPage
