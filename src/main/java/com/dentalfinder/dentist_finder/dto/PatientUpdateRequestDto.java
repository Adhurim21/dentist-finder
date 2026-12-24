package com.dentalfinder.dentist_finder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PatientUpdateRequestDto {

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

    // null removes the patient's insurance plan
    private Long insurancePlanId;

    public void setPhone(String phone) {
        this.phone = PhoneNumbers.normalize(phone);
    }
}
