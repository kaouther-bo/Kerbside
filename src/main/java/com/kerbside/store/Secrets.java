package com.kerbside.store;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.*;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.*;

/** AES-256-GCM encryption for stored secrets. Master key: KERBSIDE_SECRET env var, else a 0600 file next to the database (never inside it). */
public final class Secrets {
    private static SecretKeySpec key;
    private Secrets() { }
    private static synchronized SecretKeySpec key() throws Exception {
        if (key != null) return key;
        String env = System.getenv("KERBSIDE_SECRET"); byte[] raw;
        if (env != null && !env.isBlank()) raw = MessageDigest.getInstance("SHA-256").digest(env.getBytes(StandardCharsets.UTF_8));
        else {
            Path p = Paths.get(System.getProperty("kerbside.db", System.getProperty("user.home") + "/.kerbside/kerbside.db")).toAbsolutePath().getParent().resolve("secret.key");
            if (Files.exists(p)) raw = Base64.getDecoder().decode(Files.readString(p).trim());
            else {
                raw = new byte[32]; new SecureRandom().nextBytes(raw);
                Files.writeString(p, Base64.getEncoder().encodeToString(raw));
                try { Files.setPosixFilePermissions(p, PosixFilePermissions.fromString("rw-------")); } catch (Exception ignored) { }
            }
        }
        return key = new SecretKeySpec(raw, "AES");
    }
    public static String encrypt(String s) throws Exception {
        byte[] iv = new byte[12]; new SecureRandom().nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE, key(), new GCMParameterSpec(128, iv));
        byte[] ct = c.doFinal(s.getBytes(StandardCharsets.UTF_8)), out = new byte[12 + ct.length];
        System.arraycopy(iv, 0, out, 0, 12); System.arraycopy(ct, 0, out, 12, ct.length);
        return "enc:" + Base64.getEncoder().encodeToString(out);
    }
    /** @return the plain text, or "" when it cannot be decrypted (for example the master key changed) */
    public static String decrypt(String s) {
        if (s == null || s.isEmpty() || !s.startsWith("enc:")) return s == null ? "" : s;
        try {
            byte[] in = Base64.getDecoder().decode(s.substring(4));
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, in, 0, 12));
            return new String(c.doFinal(in, 12, in.length - 12), StandardCharsets.UTF_8);
        } catch (Exception e) { return ""; }
    }
}
