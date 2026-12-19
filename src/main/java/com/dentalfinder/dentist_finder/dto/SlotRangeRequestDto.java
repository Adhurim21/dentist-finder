package com.dentalfinder.dentist_finder.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class SlotRangeRequestDto {
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int slotMinutes;
    private Set<DayOfWeek> days = new HashSet<>();        // e.g. MONDAY..FRIDAY
    private Set<LocalDate> skipDates = new HashSet<>();   // days off
}
