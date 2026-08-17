package com.dentalfinder.dentist_finder.model;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "AppointmentRequest")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder

public class AppointmentRequest{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "dentist_id",nullable = false)
    private Dentist dentist;

    @ManyToOne
    @JoinColumn(name="patient_id",nullable = false)
    private Patient patient;

    private String message;

    private LocalDateTime requestDataTime;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;

}
