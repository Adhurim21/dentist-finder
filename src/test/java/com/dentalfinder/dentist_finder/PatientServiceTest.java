package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.repository.InsurancePlanRepository;
import com.dentalfinder.dentist_finder.repository.PatientRepository;
import com.dentalfinder.dentist_finder.security.LoginAttemptService;
import com.dentalfinder.dentist_finder.security.RefreshTokenService;
import com.dentalfinder.dentist_finder.service.AvailabilitySlotService;
import com.dentalfinder.dentist_finder.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PatientServiceTest {

    private PatientRepository patientRepository;
    private PasswordEncoder passwordEncoder;
    private RefreshTokenService refreshTokenService;
    private AvailabilitySlotService availabilitySlotService;
    private PatientService patientService;
    private Patient patient;

    @BeforeEach
    void setUp() {
        patientRepository = mock(PatientRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        refreshTokenService = mock(RefreshTokenService.class);
        availabilitySlotService = mock(AvailabilitySlotService.class);
        patientService = new PatientService(passwordEncoder, patientRepository, mock(InsurancePlanRepository.class),
                mock(LoginAttemptService.class), refreshTokenService, availabilitySlotService);

        patient = new Patient();
        patient.setId(1L);
        patient.setEmail("old@example.com");
        patient.setPassword("hashed");
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(passwordEncoder.matches("right", "hashed")).thenReturn(true);
    }

    @Test
    void changeEmail_wrongPassword_changesNothing() {
        assertThrows(IllegalArgumentException.class,
                () -> patientService.changeEmail(1L, "wrong", "new@example.com"));

        assertEquals("old@example.com", patient.getEmail());
        verify(refreshTokenService, never()).changeEmail(any(), any(), any());
    }

    @Test
    void changeEmail_takenEmail_throws() {
        when(patientRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> patientService.changeEmail(1L, "right", "taken@example.com"));
        assertEquals("old@example.com", patient.getEmail());
    }

    @Test
    void changeEmail_movesRefreshTokensToNewEmail() {
        Patient updated = patientService.changeEmail(1L, "right", " new@example.com ");

        assertEquals("new@example.com", updated.getEmail());
        verify(refreshTokenService).changeEmail("old@example.com", "new@example.com", "Patient");
    }

    @Test
    void changePassword_encodesAndRevokesSessions() {
        when(passwordEncoder.encode("newSecret456")).thenReturn("new-hash");

        patientService.changePassword(1L, "right", "newSecret456");

        assertEquals("new-hash", patient.getPassword());
        verify(refreshTokenService).revokeAllForUser("old@example.com", "Patient");
    }

    @Test
    void changePassword_wrongPassword_keepsOldPassword() {
        assertThrows(IllegalArgumentException.class,
                () -> patientService.changePassword(1L, "wrong", "newSecret456"));

        assertEquals("hashed", patient.getPassword());
        verify(refreshTokenService, never()).revokeAllForUser(any(), any());
    }

    @Test
    void deletePatient_releasesSlotsBeforeDeleting() {
        patientService.deletePatient(1L, "right");

        var order = inOrder(availabilitySlotService, patientRepository);
        order.verify(availabilitySlotService).releaseSlotsOfPatient(1L);
        order.verify(patientRepository).delete(patient);
        verify(refreshTokenService).revokeAllForUser("old@example.com", "Patient");
    }

    @Test
    void deletePatient_wrongPassword_deletesNothing() {
        assertThrows(IllegalArgumentException.class, () -> patientService.deletePatient(1L, "wrong"));

        verify(availabilitySlotService, never()).releaseSlotsOfPatient(any());
        verify(patientRepository, never()).delete(any());
    }
}
