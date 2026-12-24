package com.dentalfinder.dentist_finder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class DentistUpdateRequestDto {

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name cannot exceed 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    private String lastName;

    @NotBlank(message = "Phone is required")
    @Size(max = 20, message = "Phone cannot exceed 20 characters")
    @Pattern(regexp = PhoneNumbers.PATTERN, message = PhoneNumbers.MESSAGE)
    private String phone;

    private List<String> specialties;

    // The insurance plans this dentist accepts. Leave it out to keep the current plans.
    private List<Long> insurancePlanIds;

    // Leave it out to keep the current text; an empty text clears it
    @Size(max = 1000, message = "About cannot exceed 1000 characters")
    private String about;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City cannot exceed 100 characters")
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State cannot exceed 100 characters")
    private String state;

    @NotBlank(message = "Zip code is required")
    @Size(max = 20, message = "Zip code cannot exceed 20 characters")
    private String zipCode;

    public void setPhone(String phone) {
        this.phone = PhoneNumbers.normalize(phone);
    }
}
