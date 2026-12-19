import { useState, type FormEvent } from "react"
import "../App.css"
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom"

function getErrorMessage(data: string) {
    if (!data.trim()) return "Login failed, please try again"
    try {
        const body = JSON.parse(data)
        if (body && typeof body === "object") return Object.values(body).join(". ")
        return String(body)
    } catch {
        return data
    }
}

function LoginPage() {
    const [role, setRole] = useState("patient")
    const [email, setEmail] = useState("")
    const [password, setPassword] = useState("")
    const [error, setError] = useState("")
    const [submitting, setSubmitting] = useState(false)

    const navigate = useNavigate()
    const location = useLocation()
    const redirectTo = location.state?.from?.pathname ?? (role === "dentist" ? "/dentist-dashboard" : "/")

    if (localStorage.getItem("token")) {
        return <Navigate to={redirectTo} replace />
    }

    function getLoginUrl() {
        return role === "patient" ? "/api/patients/login" : "/api/dentists/login"
    }

    function handleRoleChange(newRole: string) {
        setRole(newRole)
        setError("")
    }

    function handleSubmit(e: FormEvent) {
        e.preventDefault()
        if (submitting) return
        handleLogin()
    }

    async function handleLogin() {
        setSubmitting(true)
        try {
            const response = await fetch(getLoginUrl(), {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email, password }),
            })
            const data = await response.text()

            if (!response.ok) {
                setError(getErrorMessage(data))
                return
            }
            setError("")
            const parsed = JSON.parse(data)
            const { token, refreshToken, ...user } = parsed
            localStorage.setItem("token", token)
            localStorage.setItem("refreshToken", refreshToken)
            localStorage.setItem("userId", parsed.id)
            localStorage.setItem("role", role)
            localStorage.setItem("user", JSON.stringify(user))
            navigate(redirectTo, { replace: true })
        } catch {
            setError("Something went wrong, please try again")
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <div className="login-signUp-page">
            <div className="login-signUp-card">
                <h1 className="title-row">Welcome Back</h1>
                <div className="role-toggle">
                    <div
                        className={
                            role === "dentist" ? "role-toggle-thumb dentist" : "role-toggle-thumb"
                        }
                    ></div>
                    <button
                        type="button"
                        className={role === "patient" ? "toggle-option active" : "toggle-option"}
                        aria-pressed={role === "patient"}
                        onClick={() => handleRoleChange("patient")}
                    >
                        Patient
                    </button>
                    <button
                        type="button"
                        className={role === "dentist" ? "toggle-option active" : "toggle-option"}
                        aria-pressed={role === "dentist"}
                        onClick={() => handleRoleChange("dentist")}
                    >
                        Dentist
                    </button>
                </div>

                <form className="login-signUp-fields" onSubmit={handleSubmit}>
                    <div className="field">
                        <label htmlFor="email">Email</label>
                        <input
                            id="email"
                            type="email"
                            autoComplete="email"
                            required
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                        />
                    </div>
                    <div className="field">
                        <label htmlFor="password">Password</label>
                        <input
                            id="password"
                            type="password"
                            autoComplete="current-password"
                            required
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                        />
                    </div>
                    <Link to="/signup" className="login-signup-subtitle">
                        Don't have an account? Sign Up
                    </Link>

                    {error && (
                        <p className="login-error" role="alert">
                            {error}
                        </p>
                    )}
                    <button type="submit" className="login-signUp-submit" disabled={submitting}>
                        {submitting ? "Logging in…" : "Log In"}
                    </button>
                </form>
            </div>
        </div>
    )
}
export default LoginPage
