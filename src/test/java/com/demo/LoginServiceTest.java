package com.demo;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class LoginServiceTest {
    private final LoginService service = new LoginService();

    @Test
    void validCredentialsReturnToken() { // TC-001 / AC-1
        String token = service.login("admin", "password123");
        assertNotNull(token);
        assertTrue(token.startsWith("TOKEN-"));
    }

    @ParameterizedTest(name = "[{index}] 用户名={0}, 密码={1}")
    @CsvSource({"admin, wrongpass", "admin, pass!123", "unknown_user, password123"})
    void wrongCredentialsReturnNull(String username, String password) { // TC-002、TC-004
        assertNull(service.login(username, password));
    }

    @Test
    void requiresBothCredentialPartsToMatch() { // LOGIN-9 回归，TC-002 / TC-004
        assertAll(
                () -> assertNull(service.login("admin", "wrongpass")),
                () -> assertNull(service.login("unknown_user", "password123")),
                () -> assertNotNull(service.login("admin", "password123"))
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void invalidUsernameReturnsNull(String username) { // TC-003
        assertNull(service.login(username, "password123"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void invalidPasswordReturnsNull(String password) { // TC-003
        assertNull(service.login("admin", password));
    }

    @ParameterizedTest
    @ValueSource(ints = {31, 32, 33})
    void usernameLengthBoundary(int length) { // TC-005
        assertNull(service.login("x".repeat(length), "password123"));
    }

    @ParameterizedTest
    @ValueSource(ints = {63, 64, 65})
    void passwordLengthBoundary(int length) { // TC-006
        assertNull(service.login("admin", "x".repeat(length)));
    }

    @Test
    void passwordIsHashedAndVerified() { // TC-007 / NFR-01
        assertNotEquals("password123", PasswordEncoder.STORED_HASH);
        assertTrue(PasswordEncoder.matches("password123"));
        assertFalse(PasswordEncoder.matches("wrongpass"));
    }

    @Test
    void loginCompletesWithinTwoSeconds() { // TC-008 / NFR-02
        assertTimeout(Duration.ofSeconds(2), () -> assertNotNull(service.login("admin", "password123")));
    }
}
