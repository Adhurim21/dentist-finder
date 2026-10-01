package com.dentalfinder.dentist_finder.dto;

import lombok.*;

import java.time.LocalDateTime;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OpenSlotDto {

    private Long id;
    LocalDateTime startTime;
    LocalDateTime endTime;

}
