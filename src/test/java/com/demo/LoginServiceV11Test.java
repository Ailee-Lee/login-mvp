package com.demo;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.demo.LoginResult.Status.*;

class LoginServiceV11Test {
    private MutableClock clock;
    private LoginService service;

    @BeforeEach
    void setup() {
        LoginService.clearAttempts();
        clock = new MutableClock();
        service = new LoginService(clock, new CaptchaService(clock, () -> 4827));
    }

    private LoginResult attempt(String password) {
        return service.authenticate("admin", password, service.newCaptcha().getId(), "4827");
    }

    private LoginResult failures(int count) {
        LoginResult result = null;
        for (int i = 0; i < count; i++) result = attempt("wrongpass");
        return result;
    }

    @Test
    void fourFailuresDoNotLock() { // TC-010
        LoginResult result = failures(4);
        assertEquals(INVALID_CREDENTIALS, result.getStatus());
        assertEquals(1, result.getRemainingAttempts());
        assertNull(result.getToken());
    }

    @Test
    void fifthFailureLocksFor15Minutes() { // TC-011
        LoginResult result = failures(5);
        assertEquals(LOCKED, result.getStatus());
        assertEquals(900, result.getRemainingLockSeconds());
        assertNull(result.getToken());
    }

    @Test
    void sixthAttemptWithCorrectPasswordIsStillLocked() { // TC-012
        failures(5);
        LoginResult result = attempt("password123");
        assertEquals(LOCKED, result.getStatus());
        assertNull(result.getToken());
    }

    @Test
    void lockExpiresAtExactly15Minutes() { // TC-013
        failures(5);
        clock.advance(Duration.ofSeconds(899));
        assertEquals(1, attempt("password123").getRemainingLockSeconds());
        clock.advance(Duration.ofSeconds(1));
        assertEquals(SUCCESS, attempt("password123").getStatus());
    }

    @Test
    void successfulLoginResetsFailures() { // TC-014
        failures(4);
        assertEquals(SUCCESS, attempt("password123").getStatus());
        assertEquals(4, attempt("wrongpass").getRemainingAttempts());
    }

    @Test
    void correctCaptchaAndCredentialsReturnToken() { // TC-015
        LoginResult result = attempt("password123");
        assertEquals(SUCCESS, result.getStatus());
        assertTrue(result.getToken().startsWith("TOKEN-"));
    }

    @Test
    void wrongOrMissingCaptchaIsRejected() { // TC-016
        assertEquals(CAPTCHA_INVALID, service.authenticate("admin", "password123", service.newCaptcha().getId(), "0000").getStatus());
        assertEquals(CAPTCHA_INVALID, service.authenticate("admin", "password123", service.newCaptcha().getId(), "").getStatus());
        assertNull(service.login("admin", "password123", null, "4827"));
    }

    @Test
    void captchaExpiresAtExactly120Seconds() { // TC-017
        String valid = service.newCaptcha().getId();
        String expired = service.newCaptcha().getId();
        clock.advance(Duration.ofSeconds(119));
        assertNotNull(service.login("admin", "password123", valid, "4827"));
        clock.advance(Duration.ofSeconds(1));
        assertNull(service.login("admin", "password123", expired, "4827"));
    }

    @Test
    void wrongAndReusedCaptchaDoNotIncreasePasswordFailures() { // TC-018
        failures(4);
        String id = service.newCaptcha().getId();
        assertEquals(CAPTCHA_INVALID, service.authenticate("admin", "wrongpass", id, "0000").getStatus());
        assertEquals(CAPTCHA_INVALID, service.authenticate("admin", "password123", id, "4827").getStatus());
        assertEquals(SUCCESS, attempt("password123").getStatus());
    }

    @Test
    void successfulChallengeCannotBeReused() { // TC-018
        String id = service.newCaptcha().getId();
        assertNotNull(service.login("admin", "password123", id, "4827"));
        assertNull(service.login("admin", "password123", id, "4827"));
    }

    static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-31T00:00:00Z");
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        @Override public Instant instant() { return now; }
        void advance(Duration amount) { now = now.plus(amount); }
    }
}
