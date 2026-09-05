package com.dentalfinder.dentist_finder.repository;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DentistPatientRelationshipRepository extends JpaRepository<AvailabilitySlot, Long> {

    @Query("SELECT DISTINCT s.patient FROM AvailabilitySlot s " +
            "WHERE s.dentist.id = :dentistId AND s.patient IS NOT NULL " +
            "AND (LOWER(s.patient.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "OR LOWER(s.patient.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Patient> findPatientsByDentistAndFirstOrLastName(
            @Param("dentistId") Long dentistId,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);

}