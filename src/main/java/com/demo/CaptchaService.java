package com.demo;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntSupplier;

/** 控制台图形字符验证码，四位随机数字、120秒有效、每个挑战仅用一次。 */
public final class CaptchaService {
    private static final Duration VALIDITY = Duration.ofMinutes(2);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String[][] DIGITS = {
        {"###", "# #", "# #", "# #", "###"},
        {" # ", "## ", " # ", " # ", "###"},
        {"###", "  #", "###", "#  ", "###"},
        {"###", "  #", " ##", "  #", "###"},
        {"# #", "# #", "###", "  #", "  #"},
        {"###", "#  ", "###", "  #", "###"},
        {"###", "#  ", "###", "# #", "###"},
        {"###", "  #", "  #", " # ", " # "},
        {"###", "# #", "###", "# #", "###"},
        {"###", "# #", "###", "  #", "###"}
    };

    private final Clock clock;
    private final IntSupplier random;
    private final Map<String, PendingChallenge> pending = new HashMap<>();

    public CaptchaService() {
        this(Clock.systemUTC(), () -> RANDOM.nextInt(10_000));
    }

    CaptchaService(Clock clock, IntSupplier random) {
        this.clock = clock;
        this.random = random;
    }

    public synchronized Challenge issue() {
        Instant now = clock.instant();
        pending.values().removeIf(c -> !now.isBefore(c.expiresAt));
        String code = String.format(Locale.ROOT, "%04d", random.getAsInt());
        String id = UUID.randomUUID().toString();
        pending.put(id, new PendingChallenge(code, now.plus(VALIDITY)));
        return new Challenge(id, render(code));
    }

    synchronized boolean verify(String id, String answer) {
        if (id == null) {
            return false;
        }
        PendingChallenge stored = pending.remove(id);
        return stored != null && clock.instant().isBefore(stored.expiresAt) && stored.code.equals(answer);
    }

    private String render(String code) {
        StringBuilder result = new StringBuilder();
        for (int row = 0; row < 5; row++) {
            for (int digit = 0; digit < code.length(); digit++) {
                result.append(DIGITS[code.charAt(digit) - '0'][row]).append("   ");
            }
            result.append(System.lineSeparator());
        }
        return result.toString();
    }

    public static final class Challenge {
        private final String id;
        private final String display;

        private Challenge(String id, String display) {
            this.id = id;
            this.display = display;
        }

        public String getId() { return id; }
        public String getDisplay() { return display; }
    }

    private static final class PendingChallenge {
        private final String code;
        private final Instant expiresAt;

        private PendingChallenge(String code, Instant expiresAt) {
            this.code = code;
            this.expiresAt = expiresAt;
        }
    }
}
