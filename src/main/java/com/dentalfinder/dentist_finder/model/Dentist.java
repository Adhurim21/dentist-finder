package com.dentalfinder.dentist_finder.model;
import com.dentalfinder.dentist_finder.service.ClinicTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Entity
@Table(name="Dentist")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder

public class Dentist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name cannot exceed 100 characters")
    private String firstName;

    @Column(nullable = false)
    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    private String lastName;

    @Column(nullable = false)
    @NotBlank(message = "Clinic name is required")
    @Size(max = 150, message = "Clinic name cannot exceed 150 characters")
    private String clinicName;

    @Column(nullable = false,unique = true)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 150, message = "Email cannot exceed 150 characters")
    private String email;

    @Column(nullable = false)
    @NotBlank(message = "Password is required")
    @JsonIgnore
    private String password;

    @Column(nullable = false)
    @NotBlank(message = "Phone is required")
    @Size(max = 20, message = "Phone cannot exceed 20 characters")
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Invalid phone number")
    private String phone;

    @Column(nullable = false)
    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address cannot exceed 255 characters")
    private String address;

    @Column(nullable = false)
    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City cannot exceed 100 characters")
    private String city;

    @Column(nullable = false)
    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State cannot exceed 100 characters")
    private String state;

    @Column(nullable = false)
    @NotBlank(message = "Zip code is required")
    @Size(max = 20, message = "Zip code cannot exceed 20 characters")
    private String zipCode;

    @ElementCollection 
    private List<String> specialties;

    // Written by the dentist; shown on their public profile
    @Column(length = 1000)
    @Size(max = 1000, message = "About cannot exceed 1000 characters")
    private String about;

    @ManyToMany
    @JoinTable(
        name = "dentist_insurance_plan",
        joinColumns = @JoinColumn(name = "dentist_id"),
        inverseJoinColumns = @JoinColumn(name = "insurance_plan_id")
    )
    private List<InsurancePlan> acceptedInsurancePlans;

    // Not a column: worked out from the state, and copied into the dentist's responses
    public String getTimeZone() {
        return ClinicTime.zoneOf(this).getId();
    }
}