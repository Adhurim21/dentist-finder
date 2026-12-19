package com.dentalfinder.dentist_finder.config;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.SlotStatus;
import com.dentalfinder.dentist_finder.repository.AvailabilitySlotRepository;
import com.dentalfinder.dentist_finder.repository.DentistRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;
import java.util.stream.Collectors;

// Dev only: keeps every demo dentist stocked with open slots for the next two weeks
@Component
@Profile("dev")
public class DevSlotTopUp {

    private final DentistRepository dentistRepository;
    private final AvailabilitySlotRepository availabilitySlotRepository;

    public DevSlotTopUp(DentistRepository dentistRepository,
                        AvailabilitySlotRepository availabilitySlotRepository) {
        this.dentistRepository = dentistRepository;
        this.availabilitySlotRepository = availabilitySlotRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void topUpSlots() {
        for (Dentist dentist : dentistRepository.findAll()) {
            Set<LocalDate> daysWithSlots = availabilitySlotRepository.findByDentistId(dentist.getId())
                    .stream()
                    .map(slot -> slot.getStartTime().toLocalDate())
                    .collect(Collectors.toSet());

            for (int i = 1; i <= 14; i++) {
                LocalDate day = LocalDate.now().plusDays(i);
                boolean weekend = day.getDayOfWeek() == DayOfWeek.SATURDAY
                        || day.getDayOfWeek() == DayOfWeek.SUNDAY;
                if (weekend || daysWithSlots.contains(day)) continue;

                int slotsToday = 2 + (int) ((dentist.getId() + day.getDayOfMonth()) % 5); // 2 to 6
                for (int hour = 9; hour < 9 + slotsToday; hour++) {
                    LocalDateTime start = LocalDateTime.of(day, LocalTime.of(hour, 0));
                    availabilitySlotRepository.save(AvailabilitySlot.builder()
                            .dentist(dentist)
                            .startTime(start)
                            .endTime(start.plusMinutes(45))
                            .status(SlotStatus.OPEN)
                            .build());
                }
            }
        }
    }
}
