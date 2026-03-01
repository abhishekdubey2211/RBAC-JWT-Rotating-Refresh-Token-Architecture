package com.sample.security.hashing;

import org.springframework.stereotype.Service;

@Service
public class Sha512HashingService extends AbstractShaHashingService {

    public Sha512HashingService() {
        super("SHA-512");
    }

    @Override
    public HashAlgorithm getAlgorithm() {
        return HashAlgorithm.SHA512;
    }
}
