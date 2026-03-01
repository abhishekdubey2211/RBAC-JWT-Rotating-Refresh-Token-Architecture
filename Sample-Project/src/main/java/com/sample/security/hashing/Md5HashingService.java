package com.sample.security.hashing;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@Service
public class Md5HashingService implements HashingService {

    @Override
    public HashAlgorithm getAlgorithm() {
        return HashAlgorithm.MD5;
    }

    @Override
    public String hash(String input) {
        return hash(input, "");
    }

    @Override
    public String hash(String input, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");

            // Use delimiter to prevent collision
            String salted = input + ":" + salt;

            byte[] digest = md.digest(
                    salted.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder()
                         .encodeToString(digest);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 algorithm not found", e);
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