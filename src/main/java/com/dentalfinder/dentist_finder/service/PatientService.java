package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.repository.InsurancePlanRepository;
import com.dentalfinder.dentist_finder.repository.PatientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    private PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;
    private final InsurancePlanRepository insurancePlanRepository;

    public PatientService(PasswordEncoder passwordEncoder, PatientRepository patientRepository, InsurancePlanRepository insurancePlanRepository) {
        this.passwordEncoder = passwordEncoder;
        this.patientRepository = patientRepository;
        this.insurancePlanRepository = insurancePlanRepository;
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
        if (patientRepository.existsByEmail(newPatient.getEmail())) {
            throw new IllegalArgumentException("There is a patient who already has this email");
        }

        InsurancePlan insurancePlan = insurancePlanRepository.findById(insurancePlanId)
                .orElseThrow(() -> new IllegalArgumentException("Insurance plan not found"));
        newPatient.setInsurancePlan(insurancePlan);

        newPatient.setPassword(passwordEncoder.encode(newPatient.getPassword()));
        return patientRepository.save(newPatient);
    }
    public Patient logInPatient(String email, String password) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(password, patient.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return patient;
    }

    public Patient getPatientById(Long id){
        return patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
    }

    public Page<Patient> searchByFirstName(String firstName, Pageable pageable){
       return patientRepository.findByFirstNameContainingIgnoreCase(firstName,pageable);
    }

    public Page<Patient>searchByLastName(String lastName,Pageable pageable){
        return patientRepository.findByLastNameContainingIgnoreCase(lastName,pageable);
    }

    public Page<Patient>searchByInsurancePlan(Long insurancePlanId,Pageable pageable){
        return patientRepository.findByInsurancePlan_Id(insurancePlanId,pageable);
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
