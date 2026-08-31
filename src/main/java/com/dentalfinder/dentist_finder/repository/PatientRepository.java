package com.dentalfinder.dentist_finder.repository;

import com.dentalfinder.dentist_finder.model.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Page<Patient> findByFirstNameContainingIgnoreCase(String firstName, Pageable pageable);

    Page<Patient> findByLastNameContainingIgnoreCase(String lastName,Pageable pageable);

    Optional<Patient> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Patient> findByPhone(String phone);

    Page<Patient> findByInsurancePlan_Id(Long insurancePlanId,Pageable pageable);
}
