package com.dentalfinder.dentist_finder.repository;
import com.dentalfinder.dentist_finder.model.Dentist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DentistRepository extends JpaRepository<Dentist,Long> {


    List<Dentist> findByFirstNameContainingIgnoreCase(String firstName);

    List<Dentist> findByLastNameContainingIgnoreCase(String lastName);

    Optional<Dentist> findByEmail(String email);


    @Query("""
        SELECT d FROM Dentist d
        WHERE LOWER(d.city) LIKE LOWER(CONCAT('%', :city, '%'))
        AND (:speciality = '' OR EXISTS (
            SELECT 1 FROM Dentist d2 JOIN d2.specialties s
            WHERE d2.id = d.id AND LOWER(s) LIKE LOWER(CONCAT('%', :speciality, '%'))
        ))
        AND (:insurancePlanId IS NULL OR EXISTS (
            SELECT 1 FROM Dentist d3 JOIN d3.acceptedInsurancePlans p
            WHERE d3.id = d.id AND p.id = :insurancePlanId
        ))
        """)
    Page<Dentist> search(@Param("city") String city,
                         @Param("speciality") String speciality,
                         @Param("insurancePlanId") Long insurancePlanId,
                         Pageable pageable);

    boolean existsByEmail(String email);
}
