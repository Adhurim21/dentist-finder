package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.repository.PatientRepository;
import org.springframework.stereotype.Service;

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
}
