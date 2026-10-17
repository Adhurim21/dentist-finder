package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.repository.InsurancePlanRepository;
import com.dentalfinder.dentist_finder.repository.PatientRepository;
import com.dentalfinder.dentist_finder.security.LoginAttemptService;
import com.dentalfinder.dentist_finder.security.RefreshTokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    private PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;
    private final InsurancePlanRepository insurancePlanRepository;
    private final LoginAttemptService loginAttemptService;
    private final RefreshTokenService refreshTokenService;
    private final AvailabilitySlotService availabilitySlotService;

    public PatientService(PasswordEncoder passwordEncoder, PatientRepository patientRepository, InsurancePlanRepository insurancePlanRepository, LoginAttemptService loginAttemptService, RefreshTokenService refreshTokenService, AvailabilitySlotService availabilitySlotService) {
        this.passwordEncoder = passwordEncoder;
        this.patientRepository = patientRepository;
        this.insurancePlanRepository = insurancePlanRepository;
        this.loginAttemptService = loginAttemptService;
        this.refreshTokenService = refreshTokenService;
        this.availabilitySlotService = availabilitySlotService;
    }

    public Patient registerPatient(Patient newPatient, Long insurancePlanId) {
        if (newPatient.getFirstName() == null || newPatient.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (newPatient.getLastName() == null || newPatient.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (newPatient.getEmail() == null || newPatient.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (patientRepository.existsByEmail(newPatient.getEmail().strip())) {
            throw new IllegalArgumentException("There is a patient who already has this email");
        }

        if (insurancePlanId != null) {
            InsurancePlan insurancePlan = insurancePlanRepository.findById(insurancePlanId)
                    .orElseThrow(() -> new IllegalArgumentException("Insurance plan not found"));
            newPatient.setInsurancePlan(insurancePlan);
        }

        newPatient.setPassword(passwordEncoder.encode(newPatient.getPassword()));
        return patientRepository.save(newPatient);
    }
    public Patient logInPatient(String email, String password) {
        loginAttemptService.checkNotLocked(email);
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(password, patient.getPassword())) {
            loginAttemptService.recordFailure(email);
            throw new IllegalArgumentException("Invalid email or password");
        }
        loginAttemptService.recordSuccess(email);
        return patient;
    }

    public Patient getPatientById(Long id){
        return patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
    }

    public Patient getPatientByEmail(String email){
        return patientRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
    }

    @Transactional
    public void deletePatient(Long id, String currentPassword){
        Patient patient = getPatientWithPassword(id, currentPassword);
        availabilitySlotService.releaseSlotsOfPatient(id);
        refreshTokenService.revokeAllForUser(patient.getEmail(), "Patient");
        patientRepository.delete(patient);
    }

    @Transactional
    public Patient changeEmail(Long id, String currentPassword, String newEmail){
        Patient patient = getPatientWithPassword(id, currentPassword);
        String email = newEmail.strip();
        if (email.equalsIgnoreCase(patient.getEmail())) {
            return patient;
        }
        if (patientRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("There is a patient who already has this email");
        }
        refreshTokenService.changeEmail(patient.getEmail(), email, "Patient");
        patient.setEmail(email);
        return patientRepository.save(patient);
    }

    // Signs out every device; the controller hands the current one a new refresh token
    @Transactional
    public Patient changePassword(Long id, String currentPassword, String newPassword){
        Patient patient = getPatientWithPassword(id, currentPassword);
        patient.setPassword(passwordEncoder.encode(newPassword));
        refreshTokenService.revokeAllForUser(patient.getEmail(), "Patient");
        return patientRepository.save(patient);
    }

    private Patient getPatientWithPassword(Long id, String currentPassword){
        Patient patient = getPatientById(id);
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, patient.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        return patient;
    }

    public Patient updatePatient(Long id,Patient updateInfo,Long insurancePlanId){
        Patient patient=patientRepository.findById(id)
                .orElseThrow(()->new IllegalArgumentException("Patient not found"));
        patient.setFirstName(updateInfo.getFirstName());
        patient.setLastName(updateInfo.getLastName());
        patient.setPhone(updateInfo.getPhone());

        InsurancePlan insurancePlan = null;
        if (insurancePlanId != null) {
            insurancePlan = insurancePlanRepository.findById(insurancePlanId)
                    .orElseThrow(() -> new IllegalArgumentException("Insurance plan not found"));
        }
        patient.setInsurancePlan(insurancePlan);

      return patientRepository.save(patient);
    }
}
