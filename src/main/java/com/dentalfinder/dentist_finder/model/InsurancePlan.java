package com.dentalfinder.dentist_finder.model;


import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="InsurancePlan")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder

public class InsurancePlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false)
    private String name;


    @ManyToOne
    @JoinColumn(name="provider_id")
    private InsuranceProvider insuranceProvider;
}
