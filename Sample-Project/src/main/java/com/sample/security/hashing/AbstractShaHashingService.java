package com.sample.security.hashing;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public abstract class AbstractShaHashingService implements HashingService {

    private final String algorithmName;

    protected AbstractShaHashingService(String algorithmName) {
        this.algorithmName = algorithmName;
    }

    @Override
    public String hash(String input) {
        return hash(input, "");
    }

    @Override
    public String hash(String input, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithmName);

            String saltedInput = input +":"+ salt;
            byte[] hashedBytes = digest.digest(
                    saltedInput.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hashedBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Hashing algorithm not found", e);
        }
    }

    @Override
    public boolean matches(String rawInput, String hashed) {
        return hash(rawInput).equals(hashed);
    }

    @Override
    public boolean matches(String rawInput, String salt, String hashed) {
        return hash(rawInput, salt).equals(hashed);
    }
}
