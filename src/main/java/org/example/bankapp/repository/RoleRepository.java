package org.example.bankapp.repository;

import org.example.bankapp.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, String> {
    Optional<Role> findById(String id);
    
    List<Role> findAll();
    
    boolean existsById(String id);
} 