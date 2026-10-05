import { Routes, Route } from "react-router-dom"
import AppLayout from "./components/AppLayout"
import HomePage from "./pages/HomePage"
import LoginPage from "./pages/LoginPage"
import SignUpPage from "./pages/SignUpPage"
import SearchPage from "./pages/SearchPage"
import BookingConfirmed from "./pages/BookingConfirmed.tsx";

function App() {
    return (
        <Routes>
            <Route element={<AppLayout />}>
                <Route path="/" element={<HomePage />} />
                <Route path="/login" element={<LoginPage />} />
                <Route path="/signup" element={<SignUpPage />} />
                <Route path="/search" element={<SearchPage />} />
                <Route path="/booking-confirmed" element={<BookingConfirmed/>}/>
            </Route>
        </Routes>
    )
}
export default App
