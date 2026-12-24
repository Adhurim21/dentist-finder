package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.repository.DentistRepository;
import com.dentalfinder.dentist_finder.repository.InsurancePlanRepository;
import com.dentalfinder.dentist_finder.security.LoginAttemptService;
import com.dentalfinder.dentist_finder.security.RefreshTokenService;
import com.dentalfinder.dentist_finder.service.AvailabilitySlotService;
import com.dentalfinder.dentist_finder.service.DentistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DentistPlansTest {

    private final DentistRepository dentistRepository = mock(DentistRepository.class);
    private final InsurancePlanRepository planRepository = mock(InsurancePlanRepository.class);
    private DentistService dentistService;
    private Dentist dentist;

    private static InsurancePlan plan(long id) {
        return InsurancePlan.builder().id(id).name("Plan " + id).build();
    }

    @BeforeEach
    void setUp() {
        dentistService = new DentistService(dentistRepository, mock(PasswordEncoder.class), planRepository,
                mock(LoginAttemptService.class), mock(RefreshTokenService.class), mock(AvailabilitySlotService.class));
        dentist = new Dentist();
        dentist.setFirstName("Emily");
        dentist.setLastName("Carter");
        dentist.setAcceptedInsurancePlans(new ArrayList<>(List.of(plan(1), plan(2))));
        when(dentistRepository.findById(1L)).thenReturn(Optional.of(dentist));
        when(dentistRepository.save(any(Dentist.class))).thenAnswer(call -> call.getArgument(0));
    }

    private Dentist update(List<InsurancePlan> plans) {
        Dentist info = new Dentist();
        info.setFirstName("Emily");
        info.setLastName("Carter");
        info.setState("MA");
        info.setAcceptedInsurancePlans(plans);
        return dentistService.updateDentist(1L, info);
    }

    @Test
    void update_replacesTheAcceptedPlans() {
        when(planRepository.findAllById(List.of(2L, 3L))).thenReturn(List.of(plan(2), plan(3)));

        Dentist saved = update(List.of(plan(2), plan(3)));

        assertEquals(List.of(2L, 3L), saved.getAcceptedInsurancePlans().stream().map(InsurancePlan::getId).toList());
    }

    @Test
    void update_withAnEmptyList_removesAllPlans() {
        when(planRepository.findAllById(List.of())).thenReturn(List.of());

        assertEquals(0, update(List.of()).getAcceptedInsurancePlans().size());
    }

    @Test
    void update_withoutPlans_keepsTheCurrentOnes() {
        Dentist saved = update(null);

        assertEquals(2, saved.getAcceptedInsurancePlans().size());
        verify(planRepository, never()).findAllById(any());
    }

    @Test
    void update_withAnUnknownPlan_isRejectedAndNothingIsSaved() {
        when(planRepository.findAllById(List.of(2L, 99L))).thenReturn(List.of(plan(2)));

        assertThrows(IllegalArgumentException.class, () -> update(List.of(plan(2), plan(99))));
        verify(dentistRepository, never()).save(any(Dentist.class));
    }

    @Test
    void update_ignoresDuplicateIds() {
        when(planRepository.findAllById(List.of(2L))).thenReturn(List.of(plan(2)));

        assertEquals(1, update(List.of(plan(2), plan(2))).getAcceptedInsurancePlans().size());
    }

    private Dentist updateAbout(String about) {
        Dentist info = new Dentist();
        info.setFirstName("Emily");
        info.setLastName("Carter");
        info.setState("MA");
        info.setAbout(about);
        return dentistService.updateDentist(1L, info);
    }

    @Test
    void about_isSavedTrimmed() {
        assertEquals("Family dentist for 12 years.", updateAbout("  Family dentist for 12 years.  ").getAbout());
    }

    @Test
    void about_blankClearsIt() {
        dentist.setAbout("Old text");
        assertEquals(null, updateAbout("   ").getAbout());
    }

    @Test
    void about_leftOut_keepsTheCurrentText() {
        dentist.setAbout("Old text");
        assertEquals("Old text", updateAbout(null).getAbout());
    }

    @Test
    void update_withAnUnknownState_isRejectedAndNothingIsSaved() {
        Dentist info = new Dentist();
        info.setState("New Yrok");

        assertThrows(IllegalArgumentException.class, () -> dentistService.updateDentist(1L, info));
        verify(dentistRepository, never()).save(any(Dentist.class));
    }
}
