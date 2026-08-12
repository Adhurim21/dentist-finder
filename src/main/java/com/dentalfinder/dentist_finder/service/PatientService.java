package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.repository.PatientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    private PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public Patient registerPatient(Patient newPatient){
        if(patientRepository.existsByEmail(newPatient.getEmail())){
            throw new IllegalArgumentException("There is a patient who already has this email");
        }
        return patientRepository.save(newPatient);
    }

    public Patient logInPatient(String email, String password){
        Patient patient=patientRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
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

    public List<Patient>searchByPhone(String phone){
        return patientRepository.findByPhone(phone);
    }

    //Latter add when appoitment request is made
    public List<Patient>searchByInsurancePlan(Long insurancePlanId){
        return patientRepository.findByInsurancePlan_Id(insurancePlanId);
    }
}
