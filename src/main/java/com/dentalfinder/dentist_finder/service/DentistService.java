package com.dentalfinder.dentist_finder.service;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.repository.DentistRepository;
import com.dentalfinder.dentist_finder.repository.InsurancePlanRepository;
import com.dentalfinder.dentist_finder.security.LoginAttemptService;
import com.dentalfinder.dentist_finder.security.RefreshTokenService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DentistService {

    private final DentistRepository dentistRepository;
    private final PasswordEncoder passwordEncoder;
    private final InsurancePlanRepository insurancePlanRepository;
    private final LoginAttemptService loginAttemptService;
    private final RefreshTokenService refreshTokenService;
    private final AvailabilitySlotService availabilitySlotService;

    public DentistService(DentistRepository dentistRepository, PasswordEncoder passwordEncoder, InsurancePlanRepository insurancePlanRepository, LoginAttemptService loginAttemptService, RefreshTokenService refreshTokenService, AvailabilitySlotService availabilitySlotService) {
        this.dentistRepository = dentistRepository;
        this.passwordEncoder = passwordEncoder;
        this.insurancePlanRepository = insurancePlanRepository;
        this.loginAttemptService = loginAttemptService;
        this.refreshTokenService = refreshTokenService;
        this.availabilitySlotService = availabilitySlotService;
    }

    public Dentist registerDentist(Dentist newDentist) {
        if (newDentist.getFirstName() == null || newDentist.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (newDentist.getLastName() == null || newDentist.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (newDentist.getEmail() == null || newDentist.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (newDentist.getPassword() == null || newDentist.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (dentistRepository.existsByEmail(newDentist.getEmail().strip())) {
            throw new IllegalArgumentException("Dentist already has an account with this email");
        }

        requireKnownState(newDentist.getState());

        if (newDentist.getAcceptedInsurancePlans() != null) {
            newDentist.setAcceptedInsurancePlans(loadPlans(newDentist.getAcceptedInsurancePlans()));
        }

        newDentist.setPassword(passwordEncoder.encode(newDentist.getPassword()));
        return dentistRepository.save(newDentist);
    }

    // The request only carries ids; every one of them has to be a real plan
    private List<InsurancePlan> loadPlans(List<InsurancePlan> chosen) {
        List<Long> planIds = chosen.stream().map(InsurancePlan::getId).distinct().toList();
        List<InsurancePlan> plans = insurancePlanRepository.findAllById(planIds);
        if (plans.size() != planIds.size()) {
            throw new IllegalArgumentException("Insurance Plan not found");
        }
        return new ArrayList<>(plans);
    }

    private void requireKnownState(String state) {
        if (!ClinicTime.isKnownState(state)) {
            throw new IllegalArgumentException("Choose a US state");
        }
    }

    public Dentist login(String email, String password) {
        loginAttemptService.checkNotLocked(email);
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        Dentist dentist = dentistRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(password, dentist.getPassword())) {
            loginAttemptService.recordFailure(email);
            throw new IllegalArgumentException("Invalid email or password");
        }
        loginAttemptService.recordSuccess(email);
        return dentist;
    }

    public Dentist getDentistById(Long id) {
        return dentistRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dentist not found"));
    }

    public Dentist getDentistByEmail(String email) {
        return dentistRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Dentist not found"));
    }

    public List<Dentist> searchByFirstName(String firstName) {
        return dentistRepository.findByFirstNameContainingIgnoreCase(firstName);
    }

    public List<Dentist> searchByLastName(String lastName) {
        return dentistRepository.findByLastNameContainingIgnoreCase(lastName);
    }

    @Transactional
    public void deleteDentist(Long id, String currentPassword) {
        Dentist dentist = getDentistWithPassword(id, currentPassword);
        availabilitySlotService.deleteSlotsOfDentist(id);
        refreshTokenService.revokeAllForUser(dentist.getEmail(), "Dentist");
        dentistRepository.delete(dentist);
    }

    @Transactional
    public Dentist changeEmail(Long id, String currentPassword, String newEmail) {
        Dentist dentist = getDentistWithPassword(id, currentPassword);
        String email = newEmail.strip();
        if (email.equalsIgnoreCase(dentist.getEmail())) {
            return dentist;
        }
        if (dentistRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("There is a dentist who already has this email");
        }
        refreshTokenService.changeEmail(dentist.getEmail(), email, "Dentist");
        dentist.setEmail(email);
        return dentistRepository.save(dentist);
    }

    // Signs out every device; the controller hands the current one a new refresh token
    @Transactional
    public Dentist changePassword(Long id, String currentPassword, String newPassword) {
        Dentist dentist = getDentistWithPassword(id, currentPassword);
        dentist.setPassword(passwordEncoder.encode(newPassword));
        refreshTokenService.revokeAllForUser(dentist.getEmail(), "Dentist");
        return dentistRepository.save(dentist);
    }

    private Dentist getDentistWithPassword(Long id, String currentPassword) {
        Dentist dentist = getDentistById(id);
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, dentist.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        return dentist;
    }

    public Dentist removeInsurancePlan(Long dentistId, Long insurancePlanId) {
        Dentist dentist = dentistRepository.findById(dentistId)
                .orElseThrow(() -> new IllegalArgumentException("Dentist not found"));

        boolean removed = dentist.getAcceptedInsurancePlans().removeIf(plan -> plan.getId().equals(insurancePlanId));

        if (!removed) {
            throw new IllegalArgumentException("This dentist does not accept that insurance plan");
        }

        return dentistRepository.save(dentist);
    }

    public Dentist addInsurancePlan(Long dentistId, Long insurancePlanId) {
        Dentist dentist = dentistRepository.findById(dentistId)
                .orElseThrow(() -> new IllegalArgumentException("Dentist not found"));
        InsurancePlan plan = insurancePlanRepository.findById(insurancePlanId)
                .orElseThrow(() -> new IllegalArgumentException("Insurance Plan not found"));

        dentist.getAcceptedInsurancePlans().add(plan);
        return dentistRepository.save(dentist);
    }

    public Dentist updateDentist(Long id, Dentist updatedInfo) {
        Dentist dentist = dentistRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No Dentist Found"));
        requireKnownState(updatedInfo.getState());
        dentist.setFirstName(updatedInfo.getFirstName());
        dentist.setLastName(updatedInfo.getLastName());
        dentist.setPhone(updatedInfo.getPhone());
        dentist.setSpecialties(updatedInfo.getSpecialties());
        dentist.setCity(updatedInfo.getCity());
        dentist.setState(updatedInfo.getState());
        dentist.setZipCode(updatedInfo.getZipCode());
        if (updatedInfo.getAbout() != null) {
            // Blank text clears it, so the About tab disappears from the public profile
            dentist.setAbout(updatedInfo.getAbout().isBlank() ? null : updatedInfo.getAbout().strip());
        }
        if (updatedInfo.getAcceptedInsurancePlans() != null) {
            dentist.setAcceptedInsurancePlans(loadPlans(updatedInfo.getAcceptedInsurancePlans()));
        }
        return dentistRepository.save(dentist);
    }

    public Page<Dentist> search(String city, String speciality, Long insurancePlanId, Pageable pageable) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City is required");
        }
            return dentistRepository.search(
                    city = city.trim(),
                    speciality == null ? "" : speciality.trim(),
                    insurancePlanId,
                    pageable);
        }
    }