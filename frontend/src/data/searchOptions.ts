// Must match the data seeded in DevDataSeeder.java

export const specialities = [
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

export const cities = [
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

export type InsurancePlanOption = { id: number; name: string }

export const insurancePlans: InsurancePlanOption[] = [
    { id: 1, name: "BrightSmile Basic" },
    { id: 2, name: "BrightSmile Plus" },
    { id: 3, name: "ClearPath Dental PPO" },
    { id: 4, name: "ClearPath Dental HMO" },
    { id: 5, name: "FamilyCare Dental" },
    { id: 6, name: "Horizon Tooth Guard" },
    { id: 7, name: "PearlShield Premier" },
    { id: 8, name: "SilverCrest Dental" },
    { id: 9, name: "TrueBite Essentials" },
    { id: 10, name: "Unity Smile Select" },
]
