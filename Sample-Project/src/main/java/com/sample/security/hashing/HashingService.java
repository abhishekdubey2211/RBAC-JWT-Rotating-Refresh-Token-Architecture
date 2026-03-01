package com.sample.security.hashing;


public interface HashingService {

    HashAlgorithm getAlgorithm();

    String hash(String input);

    String hash(String input, String salt);

    boolean matches(String rawInput, String hashed);

    boolean matches(String rawInput, String salt, String hashed);
    
    
}
