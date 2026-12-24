package com.dentalfinder.dentist_finder.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

// One card of the home page's "Shortest wait" section
@Getter
@AllArgsConstructor
public class SoonestOpeningDto {

    private DentistSearchResultDto dentist;
    private LocalDateTime nextOpening;
}
