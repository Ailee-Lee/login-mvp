package com.demo;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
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
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        String input = username + "\n" + password + "\n";
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            ConsoleApp.main(new String[0]);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
        assertTrue(captured.toString(StandardCharsets.UTF_8).contains(expected));
    }
}
