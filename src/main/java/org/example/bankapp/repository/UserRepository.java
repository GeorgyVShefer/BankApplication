package org.example.bankapp.repository;

import org.example.bankapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsById(Long id);
    Optional<User> findByUsername(String username);
}
