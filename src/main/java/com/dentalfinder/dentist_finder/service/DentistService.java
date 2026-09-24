package com.dentalfinder.dentist_finder.service;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.repository.DentistRepository;
import com.dentalfinder.dentist_finder.repository.InsurancePlanRepository;
import com.dentalfinder.dentist_finder.security.LoginAttemptService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DentistService {

    private final DentistRepository dentistRepository;
    private final PasswordEncoder passwordEncoder;
    private final InsurancePlanRepository insurancePlanRepository;
    private final LoginAttemptService loginAttemptService;

    public DentistService(DentistRepository dentistRepository, PasswordEncoder passwordEncoder, InsurancePlanRepository insurancePlanRepository, LoginAttemptService loginAttemptService) {
        this.dentistRepository = dentistRepository;
        this.passwordEncoder = passwordEncoder;
        this.insurancePlanRepository = insurancePlanRepository;
        this.loginAttemptService = loginAttemptService;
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

        newDentist.setPassword(passwordEncoder.encode(newDentist.getPassword()));
        return dentistRepository.save(newDentist);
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

    public Dentist getDentistById(Long id){
        return dentistRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dentist not found"));
    }

    public Dentist getDentistByEmail(String email){
        return dentistRepository.findByEmail(email)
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
    public void deleteDentist(Long id){
        if(!dentistRepository.existsById(id)) {
            throw new IllegalArgumentException("Dentist not found");
        }
        dentistRepository.deleteById(id);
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
    public Dentist addInsurancePlan(Long dentistId,Long insurancePlanId){
        Dentist dentist=dentistRepository.findById(dentistId)
                .orElseThrow(()->new IllegalArgumentException("Dentist not found"));
        InsurancePlan plan=insurancePlanRepository.findById(insurancePlanId)
                .orElseThrow(()->new IllegalArgumentException("Insurance Plan not found"));

        dentist.getAcceptedInsurancePlans().add(plan);
        return dentistRepository.save(dentist);
    }

    public Dentist updateDentist(Long id,Dentist updatedInfo){
        Dentist dentist=dentistRepository.findById(id)
                .orElseThrow(()->new IllegalArgumentException("No Dentist Found"));
        dentist.setFirstName(updatedInfo.getFirstName());
        dentist.setLastName(updatedInfo.getLastName());
        dentist.setPhone(updatedInfo.getPhone());
        dentist.setSpecialties(updatedInfo.getSpecialties());
        dentist.setCity(updatedInfo.getCity());
        dentist.setState(updatedInfo.getState());
        dentist.setZipCode(updatedInfo.getZipCode());
        return dentistRepository.save(dentist);
    }
}