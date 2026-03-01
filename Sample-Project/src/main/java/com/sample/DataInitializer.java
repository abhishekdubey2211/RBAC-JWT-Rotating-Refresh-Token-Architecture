//package com.sample;
//
//import org.springframework.stereotype.Component;
//
//import com.sample.service.impl.RBACBootstrapService;
//
//import jakarta.annotation.PostConstruct;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class DataInitializer {
//
//    private final RBACBootstrapService bootstrapService;
//
//    @PostConstruct
//    public void init() {
//        log.info("RBAC Initialization Starting.... ✅");
//        bootstrapService.initializeRBAC();
//    }
//}