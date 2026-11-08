import { useEffect, useRef, useState } from "react"
import { Link } from "react-router-dom"
import { MdOutlineAccountBox } from "react-icons/md";
import {useNavigate} from "react-router-dom";
import { logout } from "../auth/logout";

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
                    <Link to="/patient-profile" onClick={() => setIsOpen(false)}>Profile</Link>
                    <Link to="/patient-profile" state={{tab:"my appointment"}} className="btn btn-secondary" onClick={() => setIsOpen(false)}>
                        My Appointments
                    </Link>
                </li>
            </>
        )
    }

    async function handleLogOut() {
        setIsOpen(false)
        await logout()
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