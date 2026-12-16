package com.uday.ecommerce.service;

import org.springframework.stereotype.Service;

import com.uday.ecommerce.dto.UserResponseDTO;
import com.uday.ecommerce.entity.User;
import com.uday.ecommerce.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;

    private UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    
    }

    public UserResponseDTO getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
        .orElseThrow(()-> new RuntimeException("User not found"));
        return convertToDTO(user);
    }

    private UserResponseDTO convertToDTO(User user) {
        return new UserResponseDTO(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole().name(),
            user.getCreatedAt()
        );
    }
    
}
