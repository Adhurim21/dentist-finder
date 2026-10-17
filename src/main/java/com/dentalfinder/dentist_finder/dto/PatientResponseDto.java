package com.dentalfinder.dentist_finder.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class PatientResponseDto {

    private Long id;

    private String firstName;

    private String lastName;
    private String email;
    private String phone;
    private Long insurancePlanId;
    private String insurancePlanName;
    private String token;
    private String refreshToken;


}
