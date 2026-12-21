import { Link, Outlet, useLocation } from "react-router-dom"
import "../App.css"
import AccountMenu from "./AccountMenu.tsx";

function AppLayout() {
    // Re-render on every navigation so the header re-reads the token after login/logout
    useLocation()
    const token = localStorage.getItem("token")
    const role = localStorage.getItem("role")

    return (
        <div className="app-shell">
            <header className="app-header">
                <Link to={role === "dentist" ? "/dentist-dashboard" : "/"} className="app-brand">
                    DentFind
                </Link>
                <nav className="app-nav">
                    {token?(
                        <AccountMenu/>
                    ):(
                        <>
                            <Link to="/how-it-works" className="homepage-header">
                                How It Works
                            </Link>
                            <Link to="/list-your-practice" className="homepage-header">
                                List Your Practice
                            </Link>
                            <Link to="/login" className="btn btn-secondary">
                                Log In
                            </Link>
                            <Link to="/signup" className="btn btn-primary">
                                Sign Up
                            </Link>
                        </>
                    )}
                </nav>
            </header>
            <main className="app-main">
                <Outlet />
            </main>
        </div>
    )
}
export default AppLayout
