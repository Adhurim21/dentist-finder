import "../App.css"
import {Navigate, useNavigate} from "react-router-dom"
import {useState} from "react";
import {logout} from "../auth/logout";
import DetailsTab from "../components/profile/DetailsTab";
import AppointmentsTab from "../components/profile/AppointmentsTab";
import SecurityTab from "../components/profile/SecurityTab";

function PatientProfilePage() {
    const role = localStorage.getItem("role")
    const user = JSON.parse(localStorage.getItem("user") ?? "null")
    const patientId = Number(localStorage.getItem("userId"))
    const[activeTab,setActiveTab]=useState("details");
    const navigate = useNavigate()

    const isPatient = role === "patient" && user !== null

    async function handleLogOut() {
        await logout()
        navigate("/")
    }

    function getTitle() {
        switch (activeTab) {
            case "my appointment":
                return "My Appointments"
            case "security":
                return "Security"
            default:
                return "My details"
        }
    }

    if (!isPatient) {
        return <Navigate to="/" replace />
    }

    return (
    <div className="patient-profile-page">
        <nav className="profile-sidebar">
            <button type="button" onClick={()=>setActiveTab("details")}>
                My details</button>
            <button type="button" onClick={()=>setActiveTab("my appointment")}>
                My Appointment</button>
            <button type="button" onClick={()=>setActiveTab("security")}>
                Security</button>
            <button type="button" onClick={handleLogOut}>Log out</button>
        </nav>

        <div className="profile-content">
            <h1 className="title-row profile-title">{getTitle()}</h1>
            {activeTab==="details" && <DetailsTab patientId={patientId}/>}
            {activeTab==="my appointment" && <AppointmentsTab patientId={patientId}/>}
            {activeTab==="security" && <SecurityTab/>}
        </div>
    </div>
        )

}
export default PatientProfilePage
