import { Link, Outlet, useNavigate } from "react-router-dom"
import "../App.css"

function AppLayout() {
    const navigate = useNavigate()
    const token = localStorage.getItem("token")

    async function handleLogOut() {
        const refreshToken = localStorage.getItem("refreshToken")
        const role = localStorage.getItem("role")
        try {
            await fetch(role === "dentist" ? "/api/dentists/logout" : "/api/patients/logout", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ refreshToken }),
            })
        } catch {
            // Clear the local session even if the revoke call fails
        }
        localStorage.removeItem("token")
        localStorage.removeItem("refreshToken")
        localStorage.removeItem("userId")
        localStorage.removeItem("role")
        navigate("/login")
    }

    return (
        <div className="app-shell">
            <header className="app-header">
                <Link to="/" className="app-brand">
                    DentFind
                </Link>
                <nav className="app-nav">
                    {token ? (
                        <button type="button" className="btn btn-secondary" onClick={handleLogOut}>
                            Log Out
                        </button>
                    ) : (
                        <>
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
