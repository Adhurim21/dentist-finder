package com.dentalfinder.dentist_finder.model;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "availability_slot")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder

public class AvailabilitySlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "dentist_id",nullable = false)
    private Dentist dentist;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private boolean booked;
}
