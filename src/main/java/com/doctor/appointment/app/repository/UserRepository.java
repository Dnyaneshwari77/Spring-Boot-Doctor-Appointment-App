package com.doctor.appointment.app.repository;

import com.doctor.appointment.app.model.Doctor;
import com.doctor.appointment.app.model.Patient;
import com.doctor.appointment.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String fullName);

}

