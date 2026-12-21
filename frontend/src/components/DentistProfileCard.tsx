import { useState } from "react"
import type { Dentist } from "./DentistCard"

type TabName = "Highlights" | "About" | "Insurance" | "Location"

// The left card of a dentist's public page. The dentist's own preview uses it too,
// so what they see there is exactly what patients see.
function DentistProfileCard({ dentist, openDayCount }: { dentist: Dentist; openDayCount: number }) {
    const [tab, setTab] = useState<TabName>("Highlights")
    // The About tab only exists when the dentist has written something
    const tabs: TabName[] = dentist.about ? ["Highlights", "About", "Insurance", "Location"] : ["Highlights", "Insurance", "Location"]
    const plans = dentist.acceptedInsurancePlans ?? []

    return (
            <div className="dentist-profile-left profile-card">
                <div className="profile-header">
                    <div className="dentist-image-box profile-avatar">
                        {dentist.firstName[0]}
                        {dentist.lastName[0]}
                    </div>
                    <div>
                        <h1 className="profile-name">
                            Dr. {dentist.firstName} {dentist.lastName}
                        </h1>
                        <p className="dentist-location">{dentist.clinicName}</p>
                        <p className="dentist-location">
                            {dentist.city}, {dentist.state}
                        </p>
                    </div>
                </div>

                <div className="profile-tabs">
                    {tabs.map((name) => (
                        <button
                            key={name}
                            type="button"
                            className={name === tab ? "profile-tab active" : "profile-tab"}
                            onClick={() => setTab(name)}
                        >
                            {name}
                        </button>
                    ))}
                </div>

                <div className="profile-tab-body">
                    {tab === "Highlights" && (
                        <>
                            <h3 className="profile-section-title">What Dr. {dentist.lastName} treats</h3>
                            <div className="profile-chips">
                                {dentist.specialties.map((item) => (
                                    <span key={item} className="profile-chip">{item}</span>
                                ))}
                            </div>
                            <ul className="profile-facts">
                                <li>Accepts {plans.length} insurance {plans.length === 1 ? "plan" : "plans"}</li>
                                <li>
                                    {openDayCount > 0
                                        ? `Open appointments on ${openDayCount} upcoming days`
                                        : "No open appointments right now, check back soon"}
                                </li>
                                <li>Located in {dentist.city}, {dentist.state}</li>
                            </ul>
                        </>
                    )}
                    {tab === "About" && (
                        <>
                            <h3 className="profile-section-title">About Dr. {dentist.lastName}</h3>
                            <p className="profile-about">{dentist.about}</p>
                        </>
                    )}
                    {tab === "Insurance" && (
                        <>
                            <h3 className="profile-section-title">Accepted insurance plans</h3>
                            {plans.length > 0 ? (
                                <div className="profile-chips">
                                    {plans.map((plan) => (
                                        <span key={plan.id} className="profile-chip">{plan.name}</span>
                                    ))}
                                </div>
                            ) : (
                                <p>No insurance plans listed yet. Contact the clinic to ask about coverage.</p>
                            )}
                            <p className="profile-note">
                                Coverage depends on your plan, so confirm the details with your insurer.
                            </p>
                        </>
                    )}
                    {tab === "Location" && (
                        <>
                            <h3 className="profile-section-title">Find the clinic</h3>
                            <ul className="profile-facts">
                                <li>{dentist.clinicName}</li>
                                <li>{dentist.address}</li>
                                <li>
                                    {dentist.city}, {dentist.state} {dentist.zipCode}
                                </li>
                            </ul>
                        </>
                    )}
                </div>
            </div>
    )
}
export default DentistProfileCard
