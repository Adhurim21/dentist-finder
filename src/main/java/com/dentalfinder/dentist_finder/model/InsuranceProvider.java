package com.dentalfinder.dentist_finder.model;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name="InsuranceProvider")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder

public class InsuranceProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY )
    private Long id;

    @Column(nullable = false,unique = true)
    private String name;

}
