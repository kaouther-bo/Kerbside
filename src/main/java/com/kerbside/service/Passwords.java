package com.kerbside.service;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** PBKDF2-HMAC-SHA256 password hashing. Stored as iterations:salt:hash (Base64). */
public final class Passwords {
    private static final SecureRandom RNG = new SecureRandom();
    private static final int ITER = 120_000;
    private Passwords() { }

    public static String hash(String pw) {
        byte[] salt = new byte[16]; RNG.nextBytes(salt);
        return ITER + ":" + Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(pbkdf2(pw, salt, ITER));
    }
    public static boolean verify(String pw, String stored) {
        try {
            String[] p = stored.split(":");
            byte[] expected = Base64.getDecoder().decode(p[2]);
            return MessageDigest.isEqual(expected, pbkdf2(pw, Base64.getDecoder().decode(p[1]), Integer.parseInt(p[0])));
        } catch (RuntimeException e) { return false; }
    }
    public static String token(int bytes) {
        byte[] b = new byte[bytes]; RNG.nextBytes(b);
        StringBuilder s = new StringBuilder(); for (byte x : b) s.append(String.format("%02x", x));
        return s.toString();
    }
    private static byte[] pbkdf2(String pw, byte[] salt, int it) {
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(pw.toCharArray(), salt, it, 256)).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
}
