package com.lcudo03.medicalclinic.repository;

import com.lcudo03.medicalclinic.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}