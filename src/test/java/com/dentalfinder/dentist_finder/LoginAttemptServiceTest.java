package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.exception.TooManyAttemptsException;
import com.dentalfinder.dentist_finder.security.LoginAttemptService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginAttemptServiceTest {

    private final LoginAttemptService service = new LoginAttemptService();

    private void requestFrom(String address) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(address);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    private void failTimes(String email, int times) {
        for (int i = 0; i < times; i++) {
            service.recordFailure(email);
        }
    }

    @AfterEach
    void clearRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void sixFailures_doNotLock() {
        requestFrom("10.0.0.1");
        failTimes("mike@example.com", 6);
        assertDoesNotThrow(() -> service.checkNotLocked("mike@example.com"));
    }

    @Test
    void sevenFailures_lockTheLogin_withARetryTime() {
        requestFrom("10.0.0.1");
        failTimes("mike@example.com", 7);

        TooManyAttemptsException e = assertThrows(TooManyAttemptsException.class,
                () -> service.checkNotLocked("mike@example.com"));
        assertTrue(e.getRetryAfterSeconds() > 14 * 60 && e.getRetryAfterSeconds() <= 15 * 60 + 1);
    }

    @Test
    void emailCaseAndSpaces_doNotAvoidTheLock() {
        requestFrom("10.0.0.1");
        failTimes("mike@example.com", 7);
        assertThrows(TooManyAttemptsException.class, () -> service.checkNotLocked("  MIKE@Example.com "));
    }

    @Test
    void anotherAddress_cannotLockOutTheRealUser() {
        requestFrom("10.0.0.99");
        failTimes("mike@example.com", 7);

        requestFrom("10.0.0.1");
        assertDoesNotThrow(() -> service.checkNotLocked("mike@example.com"));
    }

    @Test
    void aSuccessfulLogin_resetsTheCount() {
        requestFrom("10.0.0.1");
        failTimes("mike@example.com", 6);
        service.recordSuccess("mike@example.com");
        failTimes("mike@example.com", 6);
        assertDoesNotThrow(() -> service.checkNotLocked("mike@example.com"));
    }
}
