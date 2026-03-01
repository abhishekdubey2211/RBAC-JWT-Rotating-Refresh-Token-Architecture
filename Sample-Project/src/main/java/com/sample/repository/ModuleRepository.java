package com.sample.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sample.model.entity.Module;

@Repository
public interface ModuleRepository extends JpaRepository<Module, Long> {

    boolean existsByModuleName(String moduleName);

    Optional<Module> findByModuleName(String moduleName);
}