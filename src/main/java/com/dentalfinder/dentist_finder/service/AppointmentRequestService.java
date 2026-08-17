package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.RequestStatus;
import com.dentalfinder.dentist_finder.repository.AvailabilitySlotRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentRequestService {
    private final AvailabilitySlotRepository availabilitySlotRepository;

    public AppointmentRequestService(AvailabilitySlotRepository availabilitySlotRepository) {
        this.availabilitySlotRepository = availabilitySlotRepository;
    }

    public List<AvailabilitySlot>findByPatientId(Long id){
        return availabilitySlotRepository.findByPatientId(id);
    }

    public List<AvailabilitySlot>findByDentistId(Long id){
        return availabilitySlotRepository.findByDentistId(id);
    }

    public List<AvailabilitySlot>findByDentistIdAndStatus(Long dentistId, RequestStatus status){
        return availabilitySlotRepository.findByDentistIdAndStatus(dentistId,status);
    }

    public AvailabilitySlot createRequest(AvailabilitySlot request){
        List<AvailabilitySlot>requestCheck=
                availabilitySlotRepository.findByDentistIdAndStatus(request.getId(),request.getStatus());

        boolean alreadyBookedAppointment=requestCheck.stream()
                .anyMatch(r->r.getStatus()==RequestStatus.CONFIRMED);

        if (alreadyBookedAppointment) {
            throw new IllegalArgumentException("This time slot is not available");
        }
            request.setStatus(RequestStatus.PENDING);
            request.setCreatedAt(LocalDateTime.now());
            return availabilitySlotRepository.save(request);
        }

        public AvailabilitySlot confirmRequest(AvailabilitySlot request){
        List<AvailabilitySlot>requestCheck=
                availabilitySlotRepository.findByDentistIdAndStatus(request.getId(),request.getStatus());

            boolean alreadyPendingAppointment=requestCheck.stream()
                    .anyMatch(r->r.getStatus()==RequestStatus.PENDING);

            if(alreadyPendingAppointment){
                throw new IllegalArgumentException("This time slot is not avaible")
            }
        }
    }
