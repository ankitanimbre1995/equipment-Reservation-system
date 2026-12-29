package com.example.equipment_reservation_system.repositories;

import com.example.equipment_reservation_system.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByMailId(String mailId);
    Optional<User> findByUsername(String userName);
}
