package com.sample.security.hashing;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class BCryptHashingService implements HashingService {

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    @Override
    public HashAlgorithm getAlgorithm() {
        return HashAlgorithm.BCRYPT;
    }

    public BCryptPasswordEncoder getPasswordEncoderAlgorithm() {
        return encoder;
    }
    
    @Override
    public String hash(String input) {
        return encoder.encode(input);
    }

    @Override
    public String hash(String input, String salt) {
        return encoder.encode(input +":"+ salt);
    }

    @Override
    public boolean matches(String rawInput, String hashed) {
        return encoder.matches(rawInput, hashed);
    }

    @Override
    public boolean matches(String rawInput, String salt, String hashed) {
        return encoder.matches(rawInput + salt, hashed);
    }
}
