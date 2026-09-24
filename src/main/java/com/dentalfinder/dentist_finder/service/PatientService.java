package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.repository.InsurancePlanRepository;
import com.dentalfinder.dentist_finder.repository.PatientRepository;
import com.dentalfinder.dentist_finder.security.LoginAttemptService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    private PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;
    private final InsurancePlanRepository insurancePlanRepository;
    private final LoginAttemptService loginAttemptService;

    public PatientService(PasswordEncoder passwordEncoder, PatientRepository patientRepository, InsurancePlanRepository insurancePlanRepository, LoginAttemptService loginAttemptService) {
        this.passwordEncoder = passwordEncoder;
        this.patientRepository = patientRepository;
        this.insurancePlanRepository = insurancePlanRepository;
        this.loginAttemptService = loginAttemptService;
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

    public void deletePatient(Long id){
        if(!patientRepository.existsById(id)){
            throw  new IllegalArgumentException("Patient not found");
        }
        patientRepository.deleteById(id);
    }

    public Patient updatePatient(Long id,Patient updateInfo){
        Patient patient=patientRepository.findById(id)
                .orElseThrow(()->new IllegalArgumentException("Patient not found"));
        patient.setFirstName(updateInfo.getFirstName());
        patient.setLastName(updateInfo.getLastName());
        patient.setPhone(updateInfo.getPhone());
        patient.setAge(updateInfo.getAge());

      return patientRepository.save(patient);
    }
}
