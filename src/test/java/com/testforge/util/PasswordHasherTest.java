package com.testforge.util;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    @Test void hashesAndVerifiesPassword(){
        char[] password="Correct-Horse-2026".toCharArray();
        String hash=PasswordHasher.hash(password);
        assertTrue(hash.startsWith("pbkdf2-sha256$"));
        assertTrue(PasswordHasher.verify(password,hash));
        assertFalse(PasswordHasher.verify("wrong-password".toCharArray(),hash));
    }
    @Test void usesUniqueSaltForEachHash(){
        char[] password="Correct-Horse-2026".toCharArray();
        assertNotEquals(PasswordHasher.hash(password),PasswordHasher.hash(password));
    }
    @Test void rejectsShortPasswordAndMalformedHash(){
        assertThrows(IllegalArgumentException.class,()->PasswordHasher.hash("short".toCharArray()));
        assertFalse(PasswordHasher.verify("password".toCharArray(),"not-a-hash"));
        assertFalse(PasswordHasher.verify(null,"pbkdf2-sha256$bad$bad$bad"));
    }
}
