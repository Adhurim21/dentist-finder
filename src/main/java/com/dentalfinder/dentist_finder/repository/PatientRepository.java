package com.dentalfinder.dentist_finder.repository;

import com.dentalfinder.dentist_finder.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findByFirstNameContainingIgnoreCase(String firstName);

    List<Patient> findByLastNameContainingIgnoreCase(String lastName);

    Optional<Patient> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Patient> findByPhone(String phone);

    List<Patient> findByInsuranceProvider_Id(Long insuranceProviderId);
}
