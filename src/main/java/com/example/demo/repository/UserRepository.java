package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    // Default method tiện lợi: trả về user hoặc null
    default User getUserByUsername(String username) {
        return findByUsername(username).orElse(null);
    }
}
