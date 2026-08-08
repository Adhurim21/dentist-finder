package com.dentalfinder.dentist_finder.service;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.repository.DentistRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DentistService {

    private final DentistRepository dentistRepository;

    public DentistService(DentistRepository dentistRepository) {
        this.dentistRepository = dentistRepository;
    }

    public Dentist registerDentist(Dentist newDentist) {
        if (dentistRepository.existsByEmail(newDentist.getEmail())) {
            throw new IllegalArgumentException("Dentist already has an account with this email");
        }
        return dentistRepository.save(newDentist);
    }
    public List<Dentist> searchByFirstName(String firstName){
        return dentistRepository.findByFirstNameContainingIgnoreCase(firstName);
    }e

    public List<Dentist> searchByLastName(String lastName){
        return dentistRepository.findByLastNameContainingIgnoreCase(lastName);
    }

    public List<Dentist>searchByCity(String city){
        return dentistRepository.findByCityContainingIgnoreCase(city);
    }

    public Optional<Dentist>searchByEmail(String email){
        return dentistRepository.findByEmail(email);
    }
    public List<Dentist>searchByInsurancePlan(Long insurancePlanId){
        return dentistRepository.findByAcceptedInsurancePlans_Id(insurancePlanId);
    }
    public List<Dentist>searchBySpeciality(String specialty){
        return dentistRepository.findBySpecialty(specialty);
    }
}