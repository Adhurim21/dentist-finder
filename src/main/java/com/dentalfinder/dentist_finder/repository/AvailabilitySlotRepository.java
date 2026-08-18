package com.dentalfinder.dentist_finder.repository;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot,Long> {

    List<AvailabilitySlot> findByDentistId(Long dentistId);

    List<AvailabilitySlot> findByDentistIdAndBooked(Long dentistId, boolean booked);

    List<AvailabilitySlot> findByPatientId(Long patientId);

}
