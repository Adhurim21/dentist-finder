import "../App.css"
import {Navigate, useLocation, useNavigate} from "react-router-dom"
import {useState} from "react";
import {logout} from "../auth/logout";
import DashboardTab from "../components/dentistDashboard/DashboardTab";
import AppointmentsTab from "../components/dentistDashboard/AppointmentsTab";
import PatientsTab from "../components/dentistDashboard/PatientsTab";
import ScheduleTab from "../components/dentistDashboard/ScheduleTab";
import DetailsTab from "../components/dentistDashboard/DetailsTab";
import SecurityTab from "../components/dentistDashboard/SecurityTab";

function DentistDashboardPage() {
    const role = localStorage.getItem("role")
    const user = JSON.parse(localStorage.getItem("user") ?? "null")
    const dentistId = Number(localStorage.getItem("userId"))
    const location = useLocation()
    const[activeTab,setActiveTab]=useState("dashboard");
    const [lastLocationKey, setLastLocationKey] = useState(location.key)
    if (lastLocationKey !== location.key) {
        setLastLocationKey(location.key)
        setActiveTab("dashboard")
    }
    const navigate = useNavigate()

    const isDentist = role === "dentist" && user !== null

    if (!isDentist) {
        return <Navigate to="/" replace />
    }

    async function handleLogOut() {
        await logout()
        navigate("/")
    }

    function getTitle() {
        switch (activeTab) {
            case "appointments":
                return "Appointments"
            case "patients":
                return "Patients"
            case "schedule":
                return "Schedule"
            case "details":
                return "Details"
            case "security":
                return "Security"
            default:
                return `Welcome Back, Dr. ${user.lastName}`
        }
    }



    return (
    <div className="patient-profile-page">
        <nav className="profile-sidebar">
            <button type="button" className={activeTab==="dashboard" ? "active" : ""} onClick={()=>setActiveTab("dashboard")}>
                Dashboard</button>
            <button type="button" className={activeTab==="appointments" ? "active" : ""} onClick={()=>setActiveTab("appointments")}>
                Appointments</button>
            <button type="button" className={activeTab==="patients" ? "active" : ""} onClick={()=>setActiveTab("patients")}>
                Patients</button>
            <button type="button" className={activeTab==="schedule" ? "active" : ""} onClick={()=>setActiveTab("schedule")}>
                Schedule</button>
            <button type="button" className={activeTab==="details" ? "active" : ""} onClick={()=>setActiveTab("details")}>
                Details</button>
            <button type="button" className={activeTab==="security" ? "active" : ""} onClick={()=>setActiveTab("security")}>
                Security</button>
            <button type="button" onClick={handleLogOut}>Log out</button>
        </nav>

        <div className="profile-content">
            <h1 className="title-row profile-title">{getTitle()}</h1>
            {activeTab==="dashboard" && <DashboardTab dentistId={dentistId}/>}
            {activeTab==="appointments" && <AppointmentsTab dentistId={dentistId}/>}
            {activeTab==="patients" && <PatientsTab dentistId={dentistId}/>}
            {activeTab==="schedule" && <ScheduleTab dentistId={dentistId}/>}
            {activeTab==="details" && <DetailsTab dentistId={dentistId}/>}
            {activeTab==="security" && <SecurityTab dentistId={dentistId}/>}
        </div>
    </div>
        )

}
export default DentistDashboardPage
