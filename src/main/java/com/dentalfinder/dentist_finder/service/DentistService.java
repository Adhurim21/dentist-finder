package com.dentalfinder.dentist_finder.service;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.repository.DentistRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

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

    public Dentist login(String email, String password) {
        Dentist dentist = dentistRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        return dentist;
    }

    public Dentist getDentistById(Long id){
        return dentistRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dentist not found"));
    }

    public List<Dentist> searchByFirstName(String firstName){
        return dentistRepository.findByFirstNameContainingIgnoreCase(firstName);
    }

    public List<Dentist> searchByLastName(String lastName){
        return dentistRepository.findByLastNameContainingIgnoreCase(lastName);
    }

    public Page<Dentist> searchByCity(String city, Pageable pageable){
        return dentistRepository.findByCityContainingIgnoreCase(city, pageable);
    }

    public Page<Dentist>searchByInsurancePlan(Long insurancePlanId,Pageable pageable){
        return dentistRepository.findByAcceptedInsurancePlans_Id(insurancePlanId,pageable);
    }
    public Page<Dentist>searchBySpeciality(String specialty, Pageable pageable){
        return dentistRepository.findBySpecialtiesContainingIgnoreCase(specialty,pageable);
    }
}