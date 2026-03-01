package com.sample.security.encryption;
import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class EncryptionServiceFactory {

    private final Map<EncryptionAlgorithm, EncryptionService> services;

    public EncryptionServiceFactory(List<EncryptionService> implementations) {
        this.services = new EnumMap<>(EncryptionAlgorithm.class);
        for (EncryptionService service : implementations) {
            services.put(service.getAlgorithm(), service);
        }
    }

    public EncryptionService get(EncryptionAlgorithm algorithm) {
        EncryptionService service = services.get(algorithm);
        if (service == null) {
            throw new IllegalArgumentException("Unsupported algorithm: " + algorithm);
        }
        return service;
    }
}