package com.uday.ecommerce.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uday.ecommerce.dto.UserResponseDTO;
import com.uday.ecommerce.dto.UserUpdateRequestDTO;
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
    
    //methhod to Update User Profile likely name

    @Transactional
    public UserResponseDTO updateUserProfile(
        String email ,
        UserUpdateRequestDTO dto) {
            User user = userRepository.findByEmail(email)
            .orElseThrow(()-> new RuntimeException("User not found"));

            user.setName(dto.getName());
            User updatedUser = userRepository.save(user);
            return convertToDTO(updatedUser);
        }
}
