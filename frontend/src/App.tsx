import { Routes, Route } from "react-router-dom"
import AppLayout from "./components/AppLayout"
import HomePage from "./pages/HomePage"
import LoginPage from "./pages/LoginPage"
import SignUpPage from "./pages/SignUpPage"
import SearchPage from "./pages/SearchPage"
import BookingConfirmed from "./pages/BookingConfirmed.tsx";
import DentistDashboardPage from "./pages/DentistDashboardPage.tsx";
import PatientProfilePage from "./pages/PatientProfilePage.tsx";
import DentistPage from "./pages/DentistPage.tsx";
import NotFoundPage from "./pages/NotFoundPage.tsx";
import ListYourPractice from "./pages/ListYourPractice.tsx";
import HowItWorks from "./pages/HowItWorks.tsx";

function App() {
    return (
        <Routes>
            <Route element={<AppLayout />}>
                <Route path="/" element={<HomePage />} />
                <Route path="/login" element={<LoginPage />} />
                <Route path="/signup" element={<SignUpPage />} />
                <Route path="/search" element={<SearchPage />} />
                <Route path="/booking-confirmed" element={<BookingConfirmed/>}/>
                <Route path="/dentist-dashboard" element={<DentistDashboardPage/>}/>
                <Route path="/patient-profile" element={<PatientProfilePage/>}/>
                <Route path="/dentist/:id" element={<DentistPage/>}/>
                <Route path="/list-your-practice" element={<ListYourPractice/>}/>
                <Route path="/how-it-works" element={<HowItWorks/>}/>
                <Route path="*" element={<NotFoundPage/>}/>
            </Route>
        </Routes>
    )
}
export default App
