package com.demo;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** 课程演示账户仅保存固定盐及 PBKDF2 哈希。 */
final class PasswordEncoder {
    static final String STORED_HASH = "J6DlkYANxiTEv61kUdppbbWYEAwWhRxCi2xlwfkVRxU=";
    private static final byte[] SALT = "software-process-login-v1".getBytes(StandardCharsets.UTF_8);

    private PasswordEncoder() {
    }

    static boolean matches(String password) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), SALT, 120_000, 256);
        try {
            byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(Base64.getDecoder().decode(STORED_HASH), actual);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("凭证校验不可用", e);
        } finally {
            spec.clearPassword();
        }
    }
}
