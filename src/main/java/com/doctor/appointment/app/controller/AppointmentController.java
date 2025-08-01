package com.doctor.appointment.app.controller;

import com.doctor.appointment.app.DTO.AppointmentRequest;
import com.doctor.appointment.app.DTO.AppointmentStatusRequest;
import com.doctor.appointment.app.model.*;
import com.doctor.appointment.app.repository.AppointmentRepository;
import com.doctor.appointment.app.repository.DoctorRepository;
import com.doctor.appointment.app.repository.PatientRepository;
import com.doctor.appointment.app.repository.UserRepository;
import com.doctor.appointment.app.services.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/appointments")

public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Autowired
    public AppointmentController(AppointmentRepository appointmentRepository, PatientRepository patientRepository, DoctorRepository doctorRepository, JwtService jwtService, UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(
            @RequestHeader("Authorization") String token,
            @RequestBody AppointmentRequest request
    ) {
        System.out.println("Request hitt...");
        String jwt = token.substring(7); // remove "Bearer "
        String userName = jwtService.extractUsername(jwt);
        System.out.println("Username: " + userName);

        User user = userRepository.findByUsername(userName)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (user.getRole() != Role.USER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only users can book appointments");
        }

        System.out.println("User profile"+ user.isProfile_completed());
        if (!user.isProfile_completed()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Please complete your profile before booking.");
        }

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setUser(user);
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());
        appointment.setStatus(AppointmentStatus.PENDING);

        appointmentRepository.save(appointment);

        return ResponseEntity.ok("Appointment booked successfully");
    }


    @GetMapping("/doctor/list")
    public ResponseEntity<?> getDoctorAppointments(@RequestHeader("Authorization") String token) {
        try {
            String jwt = token.substring(7); // remove "Bearer "
            String userName = jwtService.extractUsername(jwt);

            User user = userRepository.findByUsername(userName)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (!user.getRole().equals(Role.DOCTOR)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Not a doctor");
            }

            if (!user.isProfile_completed()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Please complete Profile first");
            }

            // ✅ No need to fetch Doctor
            List<Appointment> appointments = appointmentRepository.findByDoctorId(user.getId());

            return ResponseEntity.ok(appointments);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }


    @GetMapping("/patient/list")
    public ResponseEntity<?> getPatientAppointments(@RequestHeader("Authorization") String token) {
        try {
            String jwt = token.substring(7); // remove "Bearer "
            String userName = jwtService.extractUsername(jwt);

            User user = userRepository.findByUsername(userName)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (!user.getRole().equals(Role.USER)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Not a patient");
            }

            if (!user.isProfile_completed()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Please complete Profile first");
            }

            System.out.println("Patient ID"+user.getId());
            // ✅ No need to fetch Doctor
            List<Appointment> appointments = appointmentRepository.findByUserId(user.getId());

            return ResponseEntity.ok(appointments);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }


    @DeleteMapping("/doctor/{appointment_id}")
    public ResponseEntity<?> updateStatusOfAppointment(
            @RequestHeader("Authorization") String token,
            @PathVariable("appointment_id") Long appointmentId
            ) {

        try {
            String jwt = token.substring(7); // remove "Bearer "
            String userName = jwtService.extractUsername(jwt);

            User user = userRepository.findByUsername(userName)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (!user.getRole().equals(Role.DOCTOR)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Not a doctor");
            }

            if (!user.isProfile_completed()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Please complete Profile first");
            }

            // ✅ Get the appointment
            Appointment appointment = appointmentRepository.findById(appointmentId)
                    .orElseThrow(() -> new RuntimeException("Appointment not found"));

            Doctor doctor = appointment.getDoctor();

            if (!doctor.getUser().equals(user)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("This is not your appointment");
            }

            appointmentRepository.delete(appointment);

            return ResponseEntity.ok("Appointment deleted successfully");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

}
