package com.sample.security.hashing;
import org.springframework.stereotype.Service;

@Service
public class Sha1HashingService extends AbstractShaHashingService {

    public Sha1HashingService() {
        super("SHA-1");
    }

    @Override
    public HashAlgorithm getAlgorithm() {
        return HashAlgorithm.SHA1;
    }
}
