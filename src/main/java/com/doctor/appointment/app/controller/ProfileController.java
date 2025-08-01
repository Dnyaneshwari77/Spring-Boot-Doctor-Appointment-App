package com.doctor.appointment.app.controller;

import com.doctor.appointment.app.DTO.CompleteDoctorProfileRequest;
import com.doctor.appointment.app.DTO.CompletePatientProfileRequest;
import com.doctor.appointment.app.model.Doctor;
import com.doctor.appointment.app.model.Patient;
import com.doctor.appointment.app.model.Role;
import com.doctor.appointment.app.model.User;
import com.doctor.appointment.app.repository.DoctorRepository;
import com.doctor.appointment.app.repository.PatientRepository;
import com.doctor.appointment.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Autowired
    public ProfileController(DoctorRepository doctorRepository, UserRepository userRepository, PatientRepository patientRepository) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
    }

    @PostMapping("/doctor")
    public ResponseEntity<String> completeDoctorProfile(@RequestBody CompleteDoctorProfileRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // this is the username from the token

        System.out.println("Username:"+username);

        Optional<User> optionalUser = userRepository.findByUsername(username); // assuming email is the username

        if (optionalUser.isEmpty() || optionalUser.get().getRole() != Role.DOCTOR) {
            return ResponseEntity.badRequest().body("Invalid doctor user");
        }

        User user = optionalUser.get();

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialization(request.getSpecialization());
        doctor.setClinicAddress(request.getClinicAddress());
        doctor.setDegree(request.getDegree());
        doctor.setYearsOfExperience(request.getYearsOfExperience());
        doctor.setLicenseNumber(request.getLicenseNumber());

        user.setProfileImage(request.getPhotoUrl());
        user.setProfile_completed(true);

        doctorRepository.save(doctor);
        userRepository.save(user);

        return ResponseEntity.ok("Doctor profile completed successfully");
    }


    @PostMapping("/patient")
    public ResponseEntity<String> completePatientProfile(@RequestBody CompletePatientProfileRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Optional<User> optionalUser = userRepository.findByUsername(username);

        if (optionalUser.isEmpty() || optionalUser.get().getRole() != Role.USER) {
            return ResponseEntity.badRequest().body("Invalid patient user");
        }

        User user = optionalUser.get();

        Patient patient = new Patient();
        patient.setUser(user);
        patient.setBloodGroup(request.getBloodGroup());
        patient.setMedicalHistory(request.getMedicalHistory());
        patient.setEmergencyContact(request.getEmergencyContact());

        user.setProfileImage(request.getPhotoUrl());
        user.setProfile_completed(true);

        patientRepository.save(patient);
        userRepository.save(user);

        return ResponseEntity.ok("Patient profile completed successfully");
    }

}
