import "../App.css"
import { Navigate } from "react-router-dom"

function ProfilePage() {
    const role = localStorage.getItem("role")
    const user = JSON.parse(localStorage.getItem("user") ?? "null")

    // Profile is patient-only; dentists and logged-out visitors go home
    if (role !== "patient" || !user) {
        return <Navigate to="/" replace />
    }

    return (
        <div className="booking-confirmed-page">
            <div className="booking-confirmed-card">
                <h1 className="title-row">{user.firstName} {user.lastName}</h1>
                <p className="sub-title">Your profile</p>
            </div>
        </div>
    )
}
export default ProfilePage
