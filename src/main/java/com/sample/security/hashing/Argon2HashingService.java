package com.sample.security.hashing;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class Argon2HashingService implements HashingService {

    private final Argon2PasswordEncoder encoder =
            new Argon2PasswordEncoder(16, 32, 1, 1 << 12, 3);

	private static final PasswordEncoder ARGON2_ENCODER = new Argon2PasswordEncoder(
			16, // salt length
			32, // hash length
			1, // parallelism
			65536, // memory (64MB)
			3 // iterations
	);
    
	
    @Override
    public HashAlgorithm getAlgorithm() {
        return HashAlgorithm.ARGON2;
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
