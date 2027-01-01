package com.demo;

import java.time.Duration;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class LoginServiceTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-31T00:00:00Z"), ZoneOffset.UTC);
    private final LoginService service = new LoginService(clock, new CaptchaService(clock, () -> 4827));

    @BeforeEach
    void resetAttempts() { LoginService.clearAttempts(); }

    private String login(String username, String password) {
        return service.login(username, password, service.newCaptcha().getId(), "4827");
    }

    @Test
    void validCredentialsReturnToken() { // TC-001 / AC-1
        String token = login("admin", "password123");
        assertNotNull(token);
        assertTrue(token.startsWith("TOKEN-"));
    }

    @ParameterizedTest(name = "[{index}] 用户名={0}, 密码={1}")
    @CsvSource({"admin, wrongpass", "admin, pass!123", "unknown_user, password123"})
    void wrongCredentialsReturnNull(String username, String password) { // TC-002、TC-004
        assertNull(login(username, password));
    }

    @Test
    void requiresBothCredentialPartsToMatch() { // LOGIN-9 回归，TC-002 / TC-004
        assertAll(
                () -> assertNull(login("admin", "wrongpass")),
                () -> assertNull(login("unknown_user", "password123")),
                () -> assertNotNull(login("admin", "password123"))
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void invalidUsernameReturnsNull(String username) { // TC-003
        assertNull(login(username, "password123"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void invalidPasswordReturnsNull(String password) { // TC-003
        assertNull(login("admin", password));
    }

    @ParameterizedTest
    @ValueSource(ints = {31, 32, 33})
    void usernameLengthBoundary(int length) { // TC-005
        assertNull(login("x".repeat(length), "password123"));
    }

    @ParameterizedTest
    @ValueSource(ints = {63, 64, 65})
    void passwordLengthBoundary(int length) { // TC-006
        assertNull(login("admin", "x".repeat(length)));
    }

    @Test
    void passwordIsHashedAndVerified() { // TC-007 / NFR-01
        assertNotEquals("password123", PasswordEncoder.STORED_HASH);
        assertTrue(PasswordEncoder.matches("password123"));
        assertFalse(PasswordEncoder.matches("wrongpass"));
    }

    @Test
    void loginCompletesWithinTwoSeconds() { // TC-008 / NFR-02
        assertTimeout(Duration.ofSeconds(2), () -> assertNotNull(login("admin", "password123")));
    }
}
