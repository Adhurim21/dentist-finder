import "../App.css"
import {Navigate, useLocation, useNavigate} from "react-router-dom"
import {useState} from "react";
import {logout} from "../auth/logout";
import DetailsTab from "../components/patientProfile/DetailsTab";
import AppointmentsTab from "../components/patientProfile/AppointmentsTab";
import SecurityTab from "../components/patientProfile/SecurityTab";


function PatientProfilePage() {
    const role = localStorage.getItem("role")
    const user = JSON.parse(localStorage.getItem("user") ?? "null")
    const patientId = Number(localStorage.getItem("userId"))
    const location=useLocation();
    const[activeTab,setActiveTab]=useState(location.state?.tab??"details");
    const navigate = useNavigate()

    // The page stays mounted when a menu link points to the same route, so follow the requested tab on every navigation
    const [lastLocationKey, setLastLocationKey] = useState(location.key)
    if (lastLocationKey !== location.key) {
        setLastLocationKey(location.key)
        setActiveTab(location.state?.tab ?? "details")
    }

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
                return `Welcome back, ${user?.firstName}`
        }
    }

    if (!isPatient) {
        return <Navigate to="/" replace />
    }

    return (
    <div className="patient-profile-page">
        <nav className="profile-sidebar">
            <button type="button" className={activeTab==="details" ? "active" : ""} onClick={()=>setActiveTab("details")}>
                My details</button>
            <button type="button" className={activeTab==="my appointment" ? "active" : ""} onClick={()=>setActiveTab("my appointment")}>
                My Appointment</button>
            <button type="button" className={activeTab==="security" ? "active" : ""} onClick={()=>setActiveTab("security")}>
                Security</button>
            <button type="button" onClick={handleLogOut}>Log out</button>
        </nav>

        <div className="profile-content">
            <h1 className="title-row profile-title">{getTitle()}</h1>
            {activeTab==="details" && <DetailsTab patientId={patientId}/>}
            {activeTab==="my appointment" && <AppointmentsTab patientId={patientId}/>}
            {activeTab==="security" && <SecurityTab patientId={patientId}/>}
        </div>
    </div>
        )

}
export default PatientProfilePage
