package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.RequestStatus;
import com.dentalfinder.dentist_finder.repository.AppointmentRequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentRequestService {
    private final AppointmentRequestRepository appointmentRequestRepository;

    public AppointmentRequestService(AppointmentRequestRepository appointmentRequestRepository) {
        this.appointmentRequestRepository = appointmentRequestRepository;
    }

    public List<AvailabilitySlot>findByPatientId(Long id){
        return appointmentRequestRepository.findByPatientId(id);
    }

    public List<AvailabilitySlot>findByDentistId(Long id){
        return appointmentRequestRepository.findByDentistId(id);
    }

    public List<AvailabilitySlot>findByDentistIdAndStatus(Long dentistId, RequestStatus status){
        return appointmentRequestRepository.findByDentistIdAndStatus(dentistId,status);
    }

    public AvailabilitySlot createRequest(AvailabilitySlot request){
        List<AvailabilitySlot>requestCheck=
                appointmentRequestRepository.findByDentistIdAndStatus(request.getId(),request.getStatus());

        boolean alreadyBookedAppointment=requestCheck.stream()
                .anyMatch(r->r.getStatus()==RequestStatus.CONFIRMED);

        if (alreadyBookedAppointment) {
            throw new IllegalArgumentException("This time slot is not available");
        }
            request.setStatus(RequestStatus.PENDING);
            request.setCreatedAt(LocalDateTime.now());
            return appointmentRequestRepository.save(request);
        }

        public AvailabilitySlot confirmRequest(AvailabilitySlot request){
        List<AvailabilitySlot>requestCheck=
                appointmentRequestRepository.findByDentistIdAndStatus(request.getId(),request.getStatus());

            boolean alreadyPendingAppointment=requestCheck.stream()
                    .anyMatch(r->r.getStatus()==RequestStatus.PENDING);

            if(alreadyPendingAppointment){
                throw new IllegalArgumentException("This time slot is not avaible")
            }
        }
    }
