package com.sample.security.hashing;

import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class HashingServiceFactory {

    private final Map<HashAlgorithm, HashingService> serviceMap;

    public HashingServiceFactory(List<HashingService> services) {
        this.serviceMap = new EnumMap<>(HashAlgorithm.class);
        for (HashingService service : services) {
            serviceMap.put(service.getAlgorithm(), service);
        }
    }

    public HashingService get(HashAlgorithm algorithm) {
        HashingService service = serviceMap.get(algorithm);
        if (service == null) {
            throw new IllegalArgumentException("Unsupported algorithm: " + algorithm);
        }
        return service;
    }
}
