package com.ira.repository;

import com.ira.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByUserId(Long userId);

    Optional<User> findByUsername(String username);

    Optional<User> findByApiKey(String apiKey);
}
