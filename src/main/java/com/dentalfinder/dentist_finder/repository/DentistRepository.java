package com.dentalfinder.dentist_finder.repository;
import com.dentalfinder.dentist_finder.model.Dentist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DentistRepository extends JpaRepository<Dentist,Long> {


    List<Dentist> findByFirstNameContainingIgnoreCase(String firstName);

    List<Dentist> findByLastNameContainingIgnoreCase(String lastName);

    Page<Dentist> findByCityContainingIgnoreCase(String city, Pageable pageable);

    Optional<Dentist> findByEmail(String email);

    Page<Dentist> findByAcceptedInsurancePlans_Id(Long insurancePlanId,Pageable pageable);

    Page<Dentist> findBySpecialtiesContainingIgnoreCase(String specialty,Pageable pageable);

    boolean existsByEmail(String email);
}
