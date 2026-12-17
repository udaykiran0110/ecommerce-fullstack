package com.uday.ecommerce.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uday.ecommerce.dto.UserResponseDTO;
import com.uday.ecommerce.dto.UserUpdateRequestDTO;
import com.uday.ecommerce.entity.Role;
import com.uday.ecommerce.entity.User;
import com.uday.ecommerce.exception.ResourceNotFoundException;
import com.uday.ecommerce.repository.UserRepository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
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

        //getting all the users method for admin with pagination

        public Page<UserResponseDTO> getAllUsers(int page,int size){
            Pageable pageable = PageRequest.of(page, size);
            return userRepository.findAll(pageable)
            .map(this::convertToDTO);
        }


        //getting specific user by id

        public UserResponseDTO getUserById(Long id) {
            User user = userRepository.findById(id)
            .orElseThrow(()-> new RuntimeException("User not found"));
            return convertToDTO(user); 


        }

    
        //Deleting a user with id

       
        public void deleteUser(Long id,String adminEmail) {
            User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            if(user.getEmail().equals(adminEmail)) {
                throw new IllegalArgumentException(
                    "You cannot delete Your own Account");
             }

             userRepository.delete(user);
        }


        //deleting own customer account

        public void deleteMyAccount(String email) {
            User user = userRepository.findByEmail(email)
            .orElseThrow(()-> new ResourceNotFoundException("User not found"));

            if(user.getRole() == Role.ADMIN) {
                throw new IllegalArgumentException("ADMIN must use the admin account management process");

            }
            userRepository.delete(user);
        }




}
