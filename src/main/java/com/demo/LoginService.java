package com.demo;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** V1.1 登录服务，保留凭证校验规则并引入防暴力破解控制。 */
public class LoginService {
    private static final String VALID_USER = "admin";
    private static final int MAX_FAILURES = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(15);
    private static final Map<String, AttemptState> ATTEMPTS = new HashMap<>();

    private final Clock clock;
    private final CaptchaService captcha;

    public LoginService() {
        this(Clock.systemUTC(), new CaptchaService());
    }

    LoginService(Clock clock, CaptchaService captcha) {
        this.clock = clock;
        this.captcha = captcha;
    }

    public CaptchaService.Challenge newCaptcha() {
        return captcha.issue();
    }

    /** 成功返回模拟 Token，其他结果仍返回 null，验证码为必填前置条件。 */
    public String login(String username, String password, String challengeId, String answer) {
        return authenticate(username, password, challengeId, answer).getToken();
    }

    public LoginResult authenticate(String username, String password, String challengeId, String answer) {
        if (isInvalid(username, 32) || isInvalid(password, 64)) {
            return LoginResult.failure(LoginResult.Status.INVALID_INPUT, -1);
        }
        if (!captcha.verify(challengeId, answer)) {
            return LoginResult.failure(LoginResult.Status.CAPTCHA_INVALID, -1);
        }
        if (!VALID_USER.equals(username)) {
            return LoginResult.failure(LoginResult.Status.INVALID_CREDENTIALS, -1);
        }
        // 计数、锁定检查及校验作为一次原子业务操作，避免并发请求越过锁定阈值。
        synchronized (ATTEMPTS) {
            Instant now = clock.instant();
            AttemptState state = ATTEMPTS.get(username);
            if (state != null && state.lockedUntil != null) {
                if (now.isBefore(state.lockedUntil)) {
                    long remainingMillis = Duration.between(now, state.lockedUntil).toMillis();
                    return LoginResult.locked(Math.max(1, (remainingMillis + 999) / 1000));
                }
                ATTEMPTS.remove(username);
                state = null;
            }
            if (PasswordEncoder.matches(password)) {
                ATTEMPTS.remove(username);
                return LoginResult.success("TOKEN-" + UUID.randomUUID());
            }
            if (state == null) {
                state = new AttemptState();
                ATTEMPTS.put(username, state);
            }
            state.failures++;
            if (state.failures >= MAX_FAILURES) {
                state.lockedUntil = now.plus(LOCK_DURATION);
                return LoginResult.locked(LOCK_DURATION.getSeconds());
            }
            return LoginResult.failure(LoginResult.Status.INVALID_CREDENTIALS, MAX_FAILURES - state.failures);
        }
    }

    private boolean isInvalid(String value, int maxLength) {
        return value == null || value.isBlank() || value.length() > maxLength;
    }

    // 测试隔离：清理本进程静态模拟账户状态，避免用例间相互影响。
    static void clearAttempts() {
        synchronized (ATTEMPTS) {
            ATTEMPTS.clear();
        }
    }

    private static final class AttemptState {
        private int failures;
        private Instant lockedUntil;
    }
}
