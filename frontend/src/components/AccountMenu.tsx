import { useEffect, useRef, useState } from "react"
import { Link } from "react-router-dom"
import { MdOutlineAccountBox } from "react-icons/md";
import {useNavigate} from "react-router-dom";

function AccountMenu(){

    const [isOpen, setIsOpen] = useState(false)
    const navigate=useNavigate()
    const menuRef = useRef<HTMLDivElement>(null)

    // Close the dropdown when the user clicks anywhere outside the menu
    useEffect(() => {
        if (!isOpen) return

        function handleClickOutside(event: MouseEvent) {
            if (menuRef.current && !menuRef.current.contains(event.target as Node)) {
                setIsOpen(false)
            }
        }

        document.addEventListener("mousedown", handleClickOutside)
        return () => document.removeEventListener("mousedown", handleClickOutside)
    }, [isOpen])

    const role=localStorage.getItem("role")
    const user=JSON.parse(localStorage.getItem("user")??"null")

    function renderDentist(){
        return(
            <>
                <li>{user.firstName} {user.lastName}</li>
                <li>{user.clinicName}</li>
                <li>
                    <Link to="/dentist-dashboard" onClick={() => setIsOpen(false)}>Dashboard</Link>
                </li>
            </>
        )
    }

    function renderPatient(){
        return(
            <>
                <li>{user.firstName} {user.lastName}</li>
                <li>
                    <Link to="/profile" onClick={() => setIsOpen(false)}>Profile</Link>
                </li>
            </>
        )
    }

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
        localStorage.removeItem("user")
        navigate("/")
    }

    return (
       <div className="account-menu" ref={menuRef}>
               <button type="button" className="account-box"  onClick={()=> setIsOpen((!isOpen))}>
                   <MdOutlineAccountBox/>
               </button>


           {isOpen && (
               <ul className="account-dropdown">
                   {user&&(role==="dentist"?renderDentist():renderPatient())}

                   <li>
                       <button type="button" onClick={handleLogOut}>Log out</button>
                   </li>
               </ul>
           )}
       </div>
    )
}
export  default  AccountMenu