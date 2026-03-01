package com.sample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.sample.model.entity.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    boolean existsByEmailId(String emailId);

    boolean existsByUserName(String userName);

    Optional<UserEntity> findByEmailId(String emailId);

    Optional<UserEntity> findByUserName(String userName);

    Optional<UserEntity> findByContactNo(String contactNo);

    // 🔥 Single query for login (BEST)
    Optional<UserEntity> findByEmailIdOrUserNameOrContactNo(
            String emailId,
            String userName,
            String contactNo
    );
}