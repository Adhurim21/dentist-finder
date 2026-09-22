import { Link } from "react-router-dom"
import "../App.css"
function HomePage(){
    return(
    <div className="home-page">
        <header className="home-header">
            <h1 className="title-row home-title">Welcome to DentFind</h1>
            <div className="button-row">
                <Link to="/login" className="btn btn-secondary">Log In</Link>
                <Link to="/signup" className="btn btn-primary">Sign Up</Link>
            </div>
        </header>
        <div className="home-hero"></div>
    </div>
)
}
export default  HomePage
