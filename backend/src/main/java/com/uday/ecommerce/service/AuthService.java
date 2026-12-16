package com.uday.ecommerce.service;
import com.uday.ecommerce.dto.LoginRequestDTO;
import com.uday.ecommerce.dto.LoginResponseDTO;
import com.uday.ecommerce.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.uday.ecommerce.dto.RegisterRequestDTO;
import com.uday.ecommerce.entity.User;
import com.uday.ecommerce.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.uday.ecommerce.dto.LoginResponseDTO;

import com.uday.ecommerce.exception.EmailAlreadyExistsException;
@Service    
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }


    //Registration method 

    public String registerUser(RegisterRequestDTO dto) {

        // Check whether email already exists
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists: " + dto.getEmail());
        }

        // Create User entity
        User user = new User();

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        // Encrypt password using BCrypt
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        // Save user
        userRepository.save(user);

        return "User registered successfully!";
    }


        public LoginResponseDTO loginUser(LoginRequestDTO dto) {
            //find user by email

            User user = userRepository.findByEmail(dto.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

            // Check if the provided password matches the stored password
            if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
                throw new BadCredentialsException("Invalid email or password");
            }

            // Generate JWT token
            String token = jwtService.generateToken(user);

            // Return login response
            return new LoginResponseDTO(
                    token,
                    "Bearer",
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole().name()
            );
        }
    }
    

