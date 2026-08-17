package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.AppointmentRequest;
import com.dentalfinder.dentist_finder.model.Dentist;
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

    public List<AppointmentRequest>findByPatientId(Long id){
        return appointmentRequestRepository.findByPatientId(id);
    }

    public List<AppointmentRequest>findByDentistId(Long id){
        return appointmentRequestRepository.findByDentistId(id);
    }

    public List<AppointmentRequest>findByDentistIdAndStatus(Long dentistId, RequestStatus status){
        return appointmentRequestRepository.findByDentistIdAndStatus(dentistId,status);
    }

    public AppointmentRequest createRequest(AppointmentRequest request){
        List<AppointmentRequest>requestCheck=
                appointmentRequestRepository.findByDentistIdAndStatus(request.getId(),request.getStatus());

        boolean aleardyBookedAppointmnet=requestCheck.stream()
                .anyMatch(r->r.getStatus()==RequestStatus.CONFIRMED);

        if (aleardyBookedAppointmnet) {
            throw new IllegalArgumentException("This time slot is not available");
        }
            request.setStatus(RequestStatus.PENDING);
            request.setCreatedAt(LocalDateTime.now());
            return appointmentRequestRepository.save(request);
        }

        public AppointmentRequest confirmRequest(AppointmentRequest request){

        }
    }
