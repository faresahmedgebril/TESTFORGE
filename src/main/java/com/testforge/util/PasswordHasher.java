package com.testforge.util;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordHasher {
    private static final int ITERATIONS = 210_000;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private PasswordHasher() { }

    public static String hash(char[] password) {
        if (password == null || password.length < 10)
            throw new IllegalArgumentException("Password must contain at least 10 characters.");
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password,salt,ITERATIONS);
        return "pbkdf2-sha256$" + ITERATIONS + "$"
            + Base64.getEncoder().withoutPadding().encodeToString(salt) + "$"
            + Base64.getEncoder().withoutPadding().encodeToString(derived);
    }

    public static boolean verify(char[] password,String encoded) {
        if (password == null || encoded == null) return false;
        String[] parts = encoded.split("\\$", -1);
        if (parts.length != 4 || !"pbkdf2-sha256".equals(parts[0])) return false;
        try {
            int rounds = Integer.parseInt(parts[1]);
            if (rounds < 100_000 || rounds > 2_000_000) return false;
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            if (salt.length < 16 || expected.length != KEY_BITS / 8) return false;
            return java.security.MessageDigest.isEqual(expected,derive(password,salt,rounds));
        } catch (IllegalArgumentException e) { return false; }
    }

    private static byte[] derive(char[] password,byte[] salt,int rounds) {
        PBEKeySpec spec = new PBEKeySpec(password,salt,rounds,KEY_BITS);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException("PBKDF2 is unavailable.",e); }
        finally { spec.clearPassword(); }
    }
}
