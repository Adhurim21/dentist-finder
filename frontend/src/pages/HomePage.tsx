import "../App.css"
import {useState} from "react";


const specialities=[
    "General Dentistry",
    "Cleaning",
    "Orthodontics",
    "Pediatric Dentistry",
    "Cosmetic Dentistry",
    "Endodontics",
    "Periodontics",
    "Oral Surgery",
    "Prosthodontics",
    "Implants",
]

const cities=[
    "Boston",
    "Chicago",
    "Dallas",
    "Denver",
    "Houston",
    "Los Angeles",
    "Miami",
    "New York",
    "San Francisco",
    "Seattle",
]

const insurancePlans=[
    "BrightSmile Basic",
    "BrightSmile Plus",
    "ClearPath Dental PPO",
    "ClearPath Dental HMO",
    "FamilyCare Dental",
    "Horizon Tooth Guard",
    "PearlShield Premier",
    "SilverCrest Dental",
    "TrueBite Essentials",
    "Unity Smile Select",
]

function HomePage(){


    const[speciality,setSpeciality]=useState("");
    const [insurance,setInsurance]=useState("");
    const [city,setCity]=useState("");
    const [openField,setOpenField]=useState("")


    const filteredSpecialities = specialities.filter(item=>item.toLowerCase().startsWith(speciality.toLowerCase()))
    const filteredInsurances=insurancePlans.filter(item=>item.toLowerCase().startsWith(insurance.toLowerCase()))
    const filteredCities=cities.filter(item=>item.toLowerCase().startsWith(city.toLowerCase()))



    return(
        <div className="home-hero">
            <h1 className="title-row home-title">Find a dentist who takes<br /> your insurance </h1>
            <div className="sub-title">Search by location, speciality, and insurance plan.</div>

            <form className="search-bar">
                <div className="autocomplete">
                    <label htmlFor="city">Search city</label>
                    <input id="city"
                           className="search-field"
                           value={city}
                           type='text'
                           placeholder="City or Town"
                           onFocus={()=>setOpenField("city")}
                           onBlur={()=>setOpenField("")}
                           onChange={(e)=>{
                               setCity(e.target.value)
                               if(e.target.value===""){
                                   setOpenField("")
                               }else{
                                   setOpenField("city")
                               }
                           }}/>
                    {openField === "city" && filteredCities.length > 0 && (
                        <ul className="autocomplete-list">
                            {filteredCities.map(item=>(
                                <li key={item} onMouseDown={()=>{
                                    setCity(item)
                                    setOpenField("")
                                }}>{item}</li>
                            ))}
                        </ul>
                    )}
                </div>

                <div className="autocomplete">
                    <label htmlFor="insurance">Search insurance</label>
                    <input id="insurance"
                           className="search-field"
                           value={insurance}
                           type='text'
                           placeholder='Insurance Plan'
                           onFocus={()=>setOpenField("insurance")}
                           onBlur={()=>setOpenField("")}
                           onChange={(e)=>{
                               setInsurance(e.target.value)
                               if(e.target.value===""){
                                   setOpenField("")
                               }else{
                                   setOpenField("insurance")
                               }
                           }}/>
                    {openField === "insurance" && filteredInsurances.length > 0 && (
                        <ul className="autocomplete-list">
                            {filteredInsurances.map(item=>(
                                <li key={item} onMouseDown={()=>{
                                    setInsurance(item)
                                    setOpenField("")
                                }}>{item}</li>
                            ))}
                        </ul>
                    )}
                </div>

                <div className="autocomplete">
                    <label htmlFor="speciality">Search speciality</label>
                    <input id="speciality"
                           className="search-field"
                           value={speciality}
                           type='text'
                           placeholder="Speciality"
                           onFocus={()=>setOpenField("speciality")}
                           onBlur={()=>setOpenField("")}
                           onChange={(e)=>{
                               setSpeciality(e.target.value)
                               if(e.target.value===""){
                                   setOpenField("")
                               }else{
                                   setOpenField("speciality")
                               }
                           }}/>
                    {openField === "speciality" && filteredSpecialities.length > 0 && (
                        <ul className="autocomplete-list">
                            {filteredSpecialities.map(item=>(
                                <li key={item} onMouseDown={()=>{
                                    setSpeciality(item)
                                    setOpenField("")
                                }}>{item}</li>
                            ))}
                        </ul>
                    )}
                </div>

                <button type="submit" className="btn btn-primary">Search</button>
            </form>
        </div>
)
}
export default  HomePage
