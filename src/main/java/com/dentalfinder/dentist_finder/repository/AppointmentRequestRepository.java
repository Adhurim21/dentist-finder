package com.dentalfinder.dentist_finder.repository;


import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRequestRepository extends JpaRepository<AvailabilitySlot,Long> {


    List<AvailabilitySlot>findByPatientId(Long patient_id);

    List<AvailabilitySlot>findByDentistId(Long dentist_id);

    List<AvailabilitySlot> findByDentistIdAndStatus(Long dentistId, RequestStatus status);

    List<AvailabilitySlot> findByCreatedAtAfter(LocalDateTime date);

    List<AvailabilitySlot> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

}
