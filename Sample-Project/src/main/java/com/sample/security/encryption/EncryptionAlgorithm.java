package com.sample.security.encryption;


public enum EncryptionAlgorithm {
    AES_GCM,        // password-based AES GCM
    AES,            // raw AES with provided SecretKey
    RSA_GCM         // hybrid RSA + AES GCM
}