package com.sample.security.encryption;

public interface EncryptionService {

    EncryptionAlgorithm getAlgorithm();

    String encrypt(String plaintext, String password);

    String decrypt(String ciphertext, String password);
}