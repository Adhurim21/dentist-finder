package com.dentalfinder.dentist_finder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DentistDeleteRequestDto {

    @NotBlank(message = "Current password is required")
    private String currentPassword;
}
