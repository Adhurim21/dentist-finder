import {type FormEvent, useState} from "react";
import {useNavigate} from "react-router-dom";
import {changeEmail, changePassword, deleteAccount} from "../../api/patientApi";

function SecurityTab({patientId}: {patientId: number}) {
    const navigate = useNavigate()
    const [openForm, setOpenForm] = useState<"email" | "password" | "delete" | null>(null)

    const [newEmail, setNewEmail] = useState("")
    const [emailPassword, setEmailPassword] = useState("")
    const [emailSubmitting, setEmailSubmitting] = useState(false)
    const [emailError, setEmailError] = useState("")
    const [emailMessage, setEmailMessage] = useState("")

    const [currentPassword, setCurrentPassword] = useState("")
    const [newPassword, setNewPassword] = useState("")
    const [confirmPassword, setConfirmPassword] = useState("")
    const [passwordSubmitting, setPasswordSubmitting] = useState(false)
    const [passwordError, setPasswordError] = useState("")
    const [passwordMessage, setPasswordMessage] = useState("")

    const [deletePassword, setDeletePassword] = useState("")
    const [deleteSubmitting, setDeleteSubmitting] = useState(false)
    const [deleteError, setDeleteError] = useState("")

    // Opens one form at a time; clicking the open one closes it
    function toggleForm(form: "email" | "password" | "delete") {
        setOpenForm(openForm === form ? null : form)
    }

    async function handleChangeEmail(e: FormEvent) {
        e.preventDefault()
        if (emailSubmitting) return
        setEmailSubmitting(true)
        setEmailError("")
        setEmailMessage("")

        try {
            await changeEmail(patientId, newEmail, emailPassword)
            setEmailMessage("Your email was changed")
            setNewEmail("")
            setEmailPassword("")
        } catch (e) {
            setEmailError((e as Error).message)
        } finally {
            setEmailSubmitting(false)
        }
    }

    async function handleChangePassword(e: FormEvent) {
        e.preventDefault()
        if (passwordSubmitting) return
        setPasswordError("")
        setPasswordMessage("")
        if (newPassword !== confirmPassword) {
            setPasswordError("The new passwords do not match")
            return
        } else if (currentPassword === newPassword) {
            setPasswordError("The new password must be different from your current one")
            return
        }
        setPasswordSubmitting(true)

        try {
            await changePassword(patientId, currentPassword, newPassword)
            setPasswordMessage("Your password was changed")
            setCurrentPassword("")
            setNewPassword("")
            setConfirmPassword("")
        } catch (e) {
            setPasswordError((e as Error).message)
        } finally {
            setPasswordSubmitting(false)
        }
    }

    async function handleDeleteAccount(e: FormEvent) {
        e.preventDefault()
        if (deleteSubmitting) return
        if (!window.confirm("Delete your account? This cannot be undone.")) return
        setDeleteSubmitting(true)
        setDeleteError("")

        try {
            await deleteAccount(patientId, deletePassword)
            navigate("/")
        } catch (e) {
            setDeleteError((e as Error).message)
            setDeleteSubmitting(false)
        }
    }

    return (
        <section className="profile-security">
            <div className="security-section">
                <button type="button" className="security-toggle" onClick={() => toggleForm("email")}>
                    Change email <span>{openForm === "email" ? "▴" : "▾"}</span>
                </button>
                {openForm === "email" && (
                <form className="patient-edit-details" onSubmit={handleChangeEmail}>
                    <div className="field">
                        <label htmlFor="newEmail">New email</label>
                        <input
                            id="newEmail"
                            type="email"
                            required
                            value={newEmail}
                            onChange={(e) => setNewEmail(e.target.value)}
                        />
                    </div>
                    <div className="field">
                        <label htmlFor="emailPassword">Current password</label>
                        <input
                            id="emailPassword"
                            type="password"
                            required
                            value={emailPassword}
                            onChange={(e) => setEmailPassword(e.target.value)}
                        />
                    </div>

                    {emailError && <p className="login-error" role="alert">{emailError}</p>}
                    {emailMessage && <p role="status">{emailMessage}</p>}

                    <button type="submit" disabled={emailSubmitting}>
                        {emailSubmitting ? "Saving..." : "Change email"}
                    </button>
                </form>
                )}
            </div>

            <div className="security-section">
                <button type="button" className="security-toggle" onClick={() => toggleForm("password")}>
                    Change password <span>{openForm === "password" ? "▴" : "▾"}</span>
                </button>
                {openForm === "password" && (
                <form className="patient-edit-details" onSubmit={handleChangePassword}>
                    <div className="field">
                        <label htmlFor="currentPassword">Current password</label>
                        <input
                            id="currentPassword"
                            type="password"
                            required
                            value={currentPassword}
                            onChange={(e) => setCurrentPassword(e.target.value)}
                        />
                    </div>
                    <div className="field">
                        <label htmlFor="newPassword">New password</label>
                        <input
                            id="newPassword"
                            type="password"
                            required
                            value={newPassword}
                            onChange={(e) => setNewPassword(e.target.value)}
                        />
                    </div>
                    <div className="field">
                        <label htmlFor="confirmPassword">Confirm new password</label>
                        <input
                            id="confirmPassword"
                            type="password"
                            required
                            value={confirmPassword}
                            onChange={(e) => setConfirmPassword(e.target.value)}
                        />
                    </div>

                    {passwordError && <p className="login-error" role="alert">{passwordError}</p>}
                    {passwordMessage && <p role="status">{passwordMessage}</p>}

                    <button type="submit" disabled={passwordSubmitting}>
                        {passwordSubmitting ? "Saving..." : "Change password"}
                    </button>
                </form>
                )}
            </div>

            <div className="security-section">
                <button type="button" className="security-toggle" onClick={() => toggleForm("delete")}>
                    Delete account <span>{openForm === "delete" ? "▴" : "▾"}</span>
                </button>
                {openForm === "delete" && (
                <form className="patient-edit-details" onSubmit={handleDeleteAccount}>
                    <p>This permanently deletes your account. Your upcoming appointments will be released.</p>
                    <div className="field">
                        <label htmlFor="deletePassword">Current password</label>
                        <input
                            id="deletePassword"
                            type="password"
                            required
                            value={deletePassword}
                            onChange={(e) => setDeletePassword(e.target.value)}
                        />
                    </div>

                    {deleteError && <p className="login-error" role="alert">{deleteError}</p>}

                    <button type="submit" className="btn-danger" disabled={deleteSubmitting}>
                        {deleteSubmitting ? "Deleting..." : "Delete account"}
                    </button>
                </form>
                )}
            </div>
        </section>
    )
}
export default SecurityTab
