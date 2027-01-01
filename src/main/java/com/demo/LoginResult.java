package com.demo;

/** 登录结果，用于控制台传达状态、模拟访问凭证与剩余锁定时间。 */
public final class LoginResult {
    public enum Status { SUCCESS, INVALID_INPUT, INVALID_CREDENTIALS, CAPTCHA_INVALID, LOCKED }

    private final Status status;
    private final String token;
    private final int remainingAttempts;
    private final long remainingLockSeconds;

    private LoginResult(Status status, String token, int remainingAttempts, long remainingLockSeconds) {
        this.status = status;
        this.token = token;
        this.remainingAttempts = remainingAttempts;
        this.remainingLockSeconds = remainingLockSeconds;
    }

    static LoginResult success(String token) {
        return new LoginResult(Status.SUCCESS, token, -1, 0);
    }

    static LoginResult failure(Status status, int remainingAttempts) {
        return new LoginResult(status, null, remainingAttempts, 0);
    }

    static LoginResult locked(long remainingLockSeconds) {
        return new LoginResult(Status.LOCKED, null, 0, remainingLockSeconds);
    }

    public Status getStatus() { return status; }
    public String getToken() { return token; }
    public int getRemainingAttempts() { return remainingAttempts; }
    public long getRemainingLockSeconds() { return remainingLockSeconds; }
}
