package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.repository.AvailabilitySlotRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AvailabilitySlotService {
    private final AvailabilitySlotRepository availabilitySlotRepository;

    public AvailabilitySlotService(AvailabilitySlotRepository availabilitySlotRepository) {
        this.availabilitySlotRepository = availabilitySlotRepository;
    }

}