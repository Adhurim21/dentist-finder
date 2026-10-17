package com.dentalfinder.dentist_finder.config;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.model.InsuranceProvider;
import com.dentalfinder.dentist_finder.model.SlotStatus;
import com.dentalfinder.dentist_finder.repository.AvailabilitySlotRepository;
import com.dentalfinder.dentist_finder.repository.DentistRepository;
import com.dentalfinder.dentist_finder.repository.InsurancePlanRepository;
import com.dentalfinder.dentist_finder.repository.InsuranceProviderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Fills an empty dev database with demo dentists, insurance plans and open slots.
// Only runs with the "dev" profile, and only once (skips if the demo dentists already exist).
@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);
    private static final String DEMO_PASSWORD = "Password123!";

    private final DentistRepository dentistRepository;
    private final InsuranceProviderRepository insuranceProviderRepository;
    private final InsurancePlanRepository insurancePlanRepository;
    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataSeeder(DentistRepository dentistRepository,
                         InsuranceProviderRepository insuranceProviderRepository,
                         InsurancePlanRepository insurancePlanRepository,
                         AvailabilitySlotRepository availabilitySlotRepository,
                         PasswordEncoder passwordEncoder) {
        this.dentistRepository = dentistRepository;
        this.insuranceProviderRepository = insuranceProviderRepository;
        this.insurancePlanRepository = insurancePlanRepository;
        this.availabilitySlotRepository = availabilitySlotRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Same plan names (and insert order, which sets the ids) as frontend/src/data/searchOptions.ts
    private static final Map<String, List<String>> PLANS_BY_PROVIDER = new LinkedHashMap<>();
    static {
        PLANS_BY_PROVIDER.put("BrightSmile", List.of("BrightSmile Basic", "BrightSmile Plus"));
        PLANS_BY_PROVIDER.put("ClearPath Dental", List.of("ClearPath Dental PPO", "ClearPath Dental HMO"));
        PLANS_BY_PROVIDER.put("FamilyCare", List.of("FamilyCare Dental"));
        PLANS_BY_PROVIDER.put("Horizon", List.of("Horizon Tooth Guard"));
        PLANS_BY_PROVIDER.put("PearlShield", List.of("PearlShield Premier"));
        PLANS_BY_PROVIDER.put("SilverCrest", List.of("SilverCrest Dental"));
        PLANS_BY_PROVIDER.put("TrueBite", List.of("TrueBite Essentials"));
        PLANS_BY_PROVIDER.put("Unity Smile", List.of("Unity Smile Select"));
    }

    private record DemoDentist(String firstName, String lastName, String clinicName, String city, String state,
                               String zipCode, String phone, List<String> specialties, List<String> plans) {}

    // Cities and specialities match the lists in frontend/src/data/searchOptions.ts
    private static final List<DemoDentist> DEMO_DENTISTS = List.of(
            new DemoDentist("Emily", "Carter", "Back Bay Dental", "Boston", "MA", "02116", "6175550101",
                    List.of("General Dentistry", "Cleaning"), List.of("BrightSmile Basic", "ClearPath Dental PPO")),
            new DemoDentist("Daniel", "Nguyen", "Harbor Smiles Orthodontics", "Boston", "MA", "02110", "6175550102",
                    List.of("Orthodontics"), List.of("BrightSmile Plus", "PearlShield Premier")),
            new DemoDentist("Sofia", "Ramirez", "Little Teeth Pediatric Dental", "Boston", "MA", "02115", "6175550103",
                    List.of("Pediatric Dentistry", "Cleaning"), List.of("FamilyCare Dental", "Unity Smile Select")),
            new DemoDentist("Marcus", "Johnson", "Loop Dental Studio", "Chicago", "IL", "60601", "3125550104",
                    List.of("Cosmetic Dentistry", "Implants"), List.of("ClearPath Dental HMO", "SilverCrest Dental")),
            new DemoDentist("Hannah", "Kim", "Lakeview Family Dentistry", "Chicago", "IL", "60613", "3125550105",
                    List.of("General Dentistry", "Cleaning", "Pediatric Dentistry"), List.of("FamilyCare Dental", "BrightSmile Basic")),
            new DemoDentist("Robert", "Patel", "Uptown Endodontics", "Dallas", "TX", "75201", "2145550106",
                    List.of("Endodontics"), List.of("TrueBite Essentials", "Horizon Tooth Guard")),
            new DemoDentist("Olivia", "Brooks", "Mile High Dental", "Denver", "CO", "80202", "3035550107",
                    List.of("General Dentistry", "Periodontics"), List.of("Horizon Tooth Guard", "ClearPath Dental PPO")),
            new DemoDentist("James", "Wilson", "Bayou City Oral Surgery", "Houston", "TX", "77002", "7135550108",
                    List.of("Oral Surgery", "Implants"), List.of("SilverCrest Dental", "PearlShield Premier")),
            new DemoDentist("Aisha", "Rahman", "Sunset Smile Design", "Los Angeles", "CA", "90028", "3235550109",
                    List.of("Cosmetic Dentistry", "Prosthodontics"), List.of("PearlShield Premier", "Unity Smile Select")),
            new DemoDentist("Carlos", "Mendez", "Silver Lake Dental", "Los Angeles", "CA", "90026", "3235550110",
                    List.of("General Dentistry", "Cleaning"), List.of("BrightSmile Plus", "TrueBite Essentials")),
            new DemoDentist("Grace", "Lee", "Brickell Braces", "Miami", "FL", "33131", "3055550111",
                    List.of("Orthodontics", "Pediatric Dentistry"), List.of("FamilyCare Dental", "ClearPath Dental HMO")),
            new DemoDentist("Nathan", "Cohen", "Midtown Dental Group", "New York", "NY", "10018", "2125550112",
                    List.of("General Dentistry", "Endodontics", "Cleaning"), List.of("BrightSmile Basic", "SilverCrest Dental")),
            new DemoDentist("Priya", "Shah", "Park Slope Periodontics", "New York", "NY", "11215", "7185550113",
                    List.of("Periodontics", "Implants"), List.of("Horizon Tooth Guard", "Unity Smile Select")),
            new DemoDentist("Thomas", "Anderson", "Golden Gate Dental", "San Francisco", "CA", "94108", "4155550114",
                    List.of("Prosthodontics", "Cosmetic Dentistry"), List.of("PearlShield Premier", "TrueBite Essentials")),
            new DemoDentist("Maya", "Okafor", "Capitol Hill Dental Care", "Seattle", "WA", "98102", "2065550115",
                    List.of("General Dentistry", "Cleaning", "Oral Surgery"), List.of("ClearPath Dental PPO", "FamilyCare Dental"))
    );

    @Override
    @Transactional
    public void run(String... args) {
        if (dentistRepository.existsByEmail(demoEmail(1))) {
            log.info("Demo data already present, skipping seeding");
            return;
        }

        Map<String, InsurancePlan> plansByName = seedInsurancePlans();

        for (int i = 0; i < DEMO_DENTISTS.size(); i++) {
            DemoDentist demo = DEMO_DENTISTS.get(i);
            Dentist dentist = Dentist.builder()
                    .firstName(demo.firstName())
                    .lastName(demo.lastName())
                    .clinicName(demo.clinicName())
                    .email(demoEmail(i + 1))
                    .password(passwordEncoder.encode(DEMO_PASSWORD))
                    .phone(demo.phone())
                    .address((100 + i * 7) + " Main Street")
                    .city(demo.city())
                    .state(demo.state())
                    .zipCode(demo.zipCode())
                    .specialties(new ArrayList<>(demo.specialties()))
                    .acceptedInsurancePlans(new ArrayList<>(demo.plans().stream().map(plansByName::get).toList()))
                    .build();
            dentistRepository.save(dentist);
            seedOpenSlots(dentist, i);
        }

        log.info("Seeded {} demo dentists (emails dentist01@dentfind.dev to dentist{}@dentfind.dev, password {})",
                DEMO_DENTISTS.size(), String.format("%02d", DEMO_DENTISTS.size()), DEMO_PASSWORD);
    }

    private Map<String, InsurancePlan> seedInsurancePlans() {
        Map<String, InsurancePlan> plansByName = new HashMap<>();
        PLANS_BY_PROVIDER.forEach((providerName, planNames) -> {
            InsuranceProvider provider = insuranceProviderRepository.findByNameContainingIgnoreCase(providerName).stream()
                    .filter(p -> p.getName().equalsIgnoreCase(providerName))
                    .findFirst()
                    .orElseGet(() -> insuranceProviderRepository.save(
                            InsuranceProvider.builder().name(providerName).build()));

            List<InsurancePlan> existingPlans = insurancePlanRepository.findByInsuranceProvider_Id(provider.getId());
            for (String planName : planNames) {
                InsurancePlan plan = existingPlans.stream()
                        .filter(p -> p.getName().equalsIgnoreCase(planName))
                        .findFirst()
                        .orElseGet(() -> insurancePlanRepository.save(
                                InsurancePlan.builder().name(planName).insuranceProvider(provider).build()));
                plansByName.put(planName, plan);
            }
        });
        return plansByName;
    }

    // A few open 30-minute slots on the next weekdays, staggered per dentist so cards differ
    private void seedOpenSlots(Dentist dentist, int index) {
        LocalDate day = LocalDate.now().plusDays(1 + index % 3);
        int slotsAdded = 0;
        while (slotsAdded < 10) {
            if (day.getDayOfWeek() != DayOfWeek.SATURDAY && day.getDayOfWeek() != DayOfWeek.SUNDAY) {
                LocalTime time = LocalTime.of(9 + (index + slotsAdded) % 7, slotsAdded % 2 == 0 ? 0 : 45);
                LocalDateTime start = LocalDateTime.of(day, time);
                availabilitySlotRepository.save(AvailabilitySlot.builder()
                        .dentist(dentist)
                        .startTime(start)
                        .endTime(start.plusMinutes(45))
                        .status(SlotStatus.OPEN)
                        .build());
                slotsAdded++;
            }
            day = day.plusDays(1);
        }
    }

    private static String demoEmail(int number) {
        return String.format("dentist%02d@dentfind.dev", number);
    }
}
