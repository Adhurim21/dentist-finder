package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.model.SlotStatus;
import com.dentalfinder.dentist_finder.repository.AvailabilitySlotRepository;
import com.dentalfinder.dentist_finder.repository.DentistRepository;
import com.dentalfinder.dentist_finder.repository.PatientRepository;
import com.dentalfinder.dentist_finder.service.AvailabilitySlotService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AvailabilitySlotServiceTest {

    private AvailabilitySlotRepository slotRepository;
    private AvailabilitySlotService slotService;
    private AvailabilitySlot slot;
    private Dentist dentist;

    @BeforeEach
    void setUp() {
        slotRepository = mock(AvailabilitySlotRepository.class);
        DentistRepository dentistRepository = mock(DentistRepository.class);
        slotService = new AvailabilitySlotService(slotRepository, mock(PatientRepository.class), dentistRepository);

        dentist = new Dentist();
        dentist.setId(5L);
        Patient patient = new Patient();
        patient.setId(1L);

        slot = AvailabilitySlot.builder()
                .id(10L)
                .dentist(dentist)
                .patient(patient)
                .startTime(LocalDateTime.now().plusDays(1))
                .endTime(LocalDateTime.now().plusDays(1).plusMinutes(30))
                .status(SlotStatus.BOOKED)
                .patientNote("old note")
                .build();
        when(slotRepository.findById(10L)).thenReturn(Optional.of(slot));
        when(slotRepository.save(any(AvailabilitySlot.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(dentistRepository.findById(5L)).thenReturn(Optional.of(dentist));
    }

    @Test
    void cancelAppointment_keepsBookingAndOpensNewSlot() {
        AvailabilitySlot result = slotService.cancelAppointment(10L, 1L, "");

        assertSame(slot, result);
        assertEquals(SlotStatus.CANCELLED, result.getStatus());
        assertEquals(1L, result.getPatient().getId());

        ArgumentCaptor<AvailabilitySlot> saved = ArgumentCaptor.forClass(AvailabilitySlot.class);
        verify(slotRepository, times(2)).save(saved.capture());
        AvailabilitySlot reopened = saved.getAllValues().get(1);
        assertEquals(SlotStatus.OPEN, reopened.getStatus());
        assertNull(reopened.getPatient());
        assertEquals(slot.getStartTime(), reopened.getStartTime());
        assertEquals(slot.getEndTime(), reopened.getEndTime());
        assertSame(dentist, reopened.getDentist());
    }

    @Test
    void cancelAppointment_otherPatient_throws() {
        assertThrows(IllegalArgumentException.class, () -> slotService.cancelAppointment(10L, 2L, ""));
        verify(slotRepository, never()).save(any());
    }

    @Test
    void updatePatientNote_changesNote() {
        AvailabilitySlot result = slotService.updatePatientNote(10L, 1L, "new note");
        assertEquals("new note", result.getPatientNote());
    }

    @Test
    void updatePatientNote_otherPatient_throws() {
        assertThrows(IllegalArgumentException.class, () -> slotService.updatePatientNote(10L, 2L, "new note"));
        assertEquals("old note", slot.getPatientNote());
    }

    @Test
    void updatePatientNote_cancelledAppointment_throws() {
        slot.setStatus(SlotStatus.CANCELLED);
        assertThrows(IllegalArgumentException.class, () -> slotService.updatePatientNote(10L, 1L, "new note"));
    }

    @Test
    void updatePatientNote_pastAppointment_throws() {
        slot.setStartTime(LocalDateTime.now().minusDays(1));
        assertThrows(IllegalArgumentException.class, () -> slotService.updatePatientNote(10L, 1L, "new note"));
    }

    @Test
    void updatePatientNote_tooLong_throws() {
        assertThrows(IllegalArgumentException.class, () -> slotService.updatePatientNote(10L, 1L, "a".repeat(256)));
    }

    @Test
    void createSlot_ignoresCancelledSlotsWhenCheckingOverlap() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = start.plusMinutes(30);
        when(slotRepository.findByDentistIdAndStatusNotAndStartTimeLessThanAndEndTimeGreaterThan(
                5L, SlotStatus.CANCELLED, end, start)).thenReturn(List.of());

        AvailabilitySlot created = slotService.createSlot(5L, start, end);

        assertEquals(SlotStatus.OPEN, created.getStatus());
    }

    @Test
    void bookAppointment_pastInTheClinicsTimeZone_throws() {
        dentist.setState("NY");
        slot.setStatus(SlotStatus.OPEN);
        slot.setStartTime(LocalDateTime.now(ZoneId.of("America/New_York")).minusHours(1));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> slotService.bookAppointment(10L, 1L, ""));
        assertEquals("This slot is in the past", e.getMessage());
    }

    @Test
    void createSlot_stillAheadInTheClinicsTimeZone_isAllowed() {
        dentist.setState("Hawaii");
        LocalDateTime start = LocalDateTime.now(ZoneId.of("Pacific/Honolulu")).plusHours(1);

        AvailabilitySlot created = slotService.createSlot(5L, start, start.plusMinutes(30));

        assertEquals(SlotStatus.OPEN, created.getStatus());
    }

    @Test
    void cancelByDentist_cancelsWithoutReopeningTheTime() {
        AvailabilitySlot result = slotService.cancelByDentist(10L, 5L, " I am sick ");

        assertEquals(SlotStatus.CANCELLED, result.getStatus());
        assertEquals(Boolean.TRUE, result.getCancelledByDentist());
        assertEquals("I am sick", result.getCancellationReason());
        verify(slotRepository, times(1)).save(any());
    }

    @Test
    void cancelByDentist_otherDentist_throws() {
        assertThrows(IllegalArgumentException.class, () -> slotService.cancelByDentist(10L, 6L, "I am sick"));
        verify(slotRepository, never()).save(any());
    }

    @Test
    void cancelByDentist_withoutReason_throws() {
        assertThrows(IllegalArgumentException.class, () -> slotService.cancelByDentist(10L, 5L, "  "));
        verify(slotRepository, never()).save(any());
    }

    @Test
    void cancelAppointment_savesThePatientsReason() {
        AvailabilitySlot result = slotService.cancelAppointment(10L, 1L, " Out of town ");

        assertEquals(Boolean.FALSE, result.getCancelledByDentist());
        assertEquals("Out of town", result.getCancellationReason());
        assertEquals("old note", result.getPatientNote());
    }

    @Test
    void deleteOpenSlot_removesTheDentistsOwnOpenSlot() {
        slot.setStatus(SlotStatus.OPEN);

        slotService.deleteOpenSlot(10L, 5L);

        verify(slotRepository).delete(slot);
    }

    @Test
    void deleteOpenSlot_bookedOrSomeoneElses_throws() {
        assertThrows(IllegalArgumentException.class, () -> slotService.deleteOpenSlot(10L, 5L));
        slot.setStatus(SlotStatus.OPEN);
        assertThrows(IllegalArgumentException.class, () -> slotService.deleteOpenSlot(10L, 6L));
        verify(slotRepository, never()).delete(any());
    }
}
