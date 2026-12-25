import { useState } from "react"

type Props = {
    dentist: { id: number; firstName: string; lastName: string }
    className?: string
}

// Shows public/dentists/<id>.jpg, or the dentist's initials when there is no photo
function DentistPhoto({ dentist, className = "" }: Props) {
    const [missingId, setMissingId] = useState<number | null>(null)

    return (
        <div className={`dentist-image-box ${className}`}>
            {missingId === dentist.id ? (
                <>
                    {dentist.firstName[0]}
                    {dentist.lastName[0]}
                </>
            ) : (
                <img src={`/dentists/${dentist.id}.jpg`} alt="" onError={() => setMissingId(dentist.id)} />
            )}
        </div>
    )
}
export default DentistPhoto