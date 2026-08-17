package com.dentalfinder.dentist_finder.repository;


import com.dentalfinder.dentist_finder.model.AppointmentRequest;
import com.dentalfinder.dentist_finder.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public interface AppointmentRequestRepository extends JpaRepository<AppointmentRequest,Long> {


    List<AppointmentRequest>findByPatientId(Long patient_id);

    List<AppointmentRequest>findByDentistId(Long dentist_id);

    List<AppointmentRequest> findByDentistIdAndStatus(Long dentistId, RequestStatus status);

    List<AppointmentRequest> findByCreatedAtAfter(LocalDateTime date);

    List<AppointmentRequest> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

}
