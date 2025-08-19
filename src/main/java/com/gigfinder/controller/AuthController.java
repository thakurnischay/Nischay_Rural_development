package com.gigfinder.controller;

import com.gigfinder.dto.LoginDTO;
import com.gigfinder.dto.RegisterDTO;
import com.gigfinder.model.ClientProfile;
import com.gigfinder.model.User;
import com.gigfinder.model.WorkerProfile;
import com.gigfinder.model.enums.Role;
import com.gigfinder.repository.ClientProfileRepository;
import com.gigfinder.repository.UserRepository;
import com.gigfinder.repository.WorkerProfileRepository;
import com.gigfinder.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClientProfileRepository clientProfileRepository;
    
    @Autowired
    private WorkerProfileRepository workerProfileRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterDTO dto) {
        try {
            // Check if email already exists
            Optional<User> existingUser = userRepository.findByEmail(dto.getEmail());
            if (existingUser.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error","Registration failed",
                                     "message","Email already exists: " + dto.getEmail()));
            }

            // 1) Create and save USER
            User user = User.builder()
                    .name(dto.getName())
                    .email(dto.getEmail())
                    .phone(dto.getPhone())
                    .passwordHash(passwordEncoder.encode(dto.getPassword()))
                    .role(dto.getRole())  // Use the role from DTO
                    .build();

            User savedUser = userRepository.save(user);

            // 2) Create appropriate profile based on role
            if (dto.getRole() == Role.CLIENT) {
                ClientProfile clientProfile = ClientProfile.builder()
                        .user(savedUser)
                        .address("N/A")                 // can be extended later in DTO
                        .preferredPaymentMethod(null)
                        .build();
                clientProfileRepository.save(clientProfile);
            } else if (dto.getRole() == Role.WORKER) {
                WorkerProfile workerProfile = WorkerProfile.builder()
                        .user(savedUser)
                        .skills("")  // can be updated later
                        .radiusKm(5)
                        .verificationStatus(com.gigfinder.model.enums.VerificationStatus.PENDING)
                        .build();
                workerProfileRepository.save(workerProfile);
            }

            // Response
            Map<String, Object> response = new HashMap<>();
            response.put("id", savedUser.getId());
            response.put("name", savedUser.getName());
            response.put("email", savedUser.getEmail());
            response.put("role", savedUser.getRole().name());
            response.put("message", "User registered successfully");

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error","Registration failed","message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO dto) {
        try {
            User user = userRepository.findByEmail(dto.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found with email: " + dto.getEmail()));

            if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error","Authentication failed","message","Invalid email or password"));
            }

            String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

            return ResponseEntity.ok(
                    Map.of(
                        "token", token,
                        "user", Map.of("id", user.getId(),"name", user.getName(),"email", user.getEmail(),"role", user.getRole().name()),
                        "message", "Login successful"
                    )
            );

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error","Login failed","message", e.getMessage()));
        }
    }
}
