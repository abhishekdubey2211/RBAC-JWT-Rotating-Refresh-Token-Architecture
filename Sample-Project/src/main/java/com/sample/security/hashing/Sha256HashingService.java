package com.sample.security.hashing;

import org.springframework.stereotype.Service;

@Service
public class Sha256HashingService extends AbstractShaHashingService {

    public Sha256HashingService() {
        super("SHA-256");
    }

    @Override
    public HashAlgorithm getAlgorithm() {
        return HashAlgorithm.SHA256;
    }
}
