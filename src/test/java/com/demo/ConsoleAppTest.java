package com.demo;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.parallel.ResourceLock;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleAppTest {
    @ParameterizedTest
    @CsvSource({
        "admin, password123, 登录成功，访问凭证：TOKEN-",
        "admin, wrongpass, 账号或密码错误",
        "'', password123, 请输入账号",
        "admin, '', 请输入密码"
    })
    @ResourceLock("console streams")
    void displaysExpectedPrompt(String username, String password, String expected) { // TC-009
        assertTrue(runConsole(username + "\n" + password + "\n4827\n").contains(expected));
    }

    @Test
    @ResourceLock("console streams")
    void missingUsernameAtEndOfInputIsHandled() { // TC-009 审查回归
        assertTrue(runConsole("").contains("请输入账号"));
    }

    @Test
    @ResourceLock("console streams")
    void missingPasswordAtEndOfInputIsHandled() { // TC-009 审查回归
        assertTrue(runConsole("admin\n").contains("请输入密码"));
    }

    private String runConsole(String input) {
        LoginService.clearAttempts();
        Clock clock = Clock.fixed(Instant.parse("2026-12-31T00:00:00Z"), ZoneOffset.UTC);
        LoginService service = new LoginService(clock, new CaptchaService(clock, () -> 4827));
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(input); PrintStream stream = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
            ConsoleApp.run(scanner, stream, service);
        }
        return captured.toString(StandardCharsets.UTF_8);
    }

    @Test
    void displaysFourDigitGraphicsAndToken() { // TC-019
        String output = runConsole("admin\npassword123\n4827\n");
        assertTrue(output.contains("四位图形字符验证码"));
        assertTrue(output.contains("# #   ###   ###   ###"));
        assertTrue(output.contains("登录成功，访问凭证：TOKEN-"));
    }

    @Test
    void displaysCaptchaFailureAndLockMessage() {
        String invalid = runConsole("admin\npassword123\n0000\n");
        assertTrue(invalid.contains("验证码错误"));
        String input = "admin\nwrongpass\n4827\n".repeat(5);
        String locked = runConsole(input);
        assertTrue(locked.contains("剩余尝试次数：1"));
        assertTrue(locked.contains("账户已锁定，剩余 900 秒"));
    }
}
