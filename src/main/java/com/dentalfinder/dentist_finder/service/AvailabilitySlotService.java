package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.model.SlotStatus;
import com.dentalfinder.dentist_finder.repository.AvailabilitySlotRepository;
import com.dentalfinder.dentist_finder.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AvailabilitySlotService {
    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final PatientRepository patientRepository;

    public AvailabilitySlotService(AvailabilitySlotRepository availabilitySlotRepository,
                                   PatientRepository patientRepository) {
        this.availabilitySlotRepository = availabilitySlotRepository;
        this.patientRepository = patientRepository;
    }

    public List<AvailabilitySlot> findByDentistId(Long id){
        return availabilitySlotRepository.findByDentistId(id);
    }

    public List<AvailabilitySlot> findByPatientId(Long id){
        return availabilitySlotRepository.findByPatientId(id);
    }

    public AvailabilitySlot bookAppointment(Long slotId, Long patientId) {
        AvailabilitySlot appointmentSlot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (appointmentSlot.getStatus() == SlotStatus.BOOKED) {
            throw new IllegalArgumentException("Slot is booked");
        }
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("No patient found"));

        appointmentSlot.setStatus(SlotStatus.BOOKED);
        appointmentSlot.setPatient(patient);
        appointmentSlot.setBookedAt(LocalDateTime.now());
        return availabilitySlotRepository.save(appointmentSlot);
    }
}