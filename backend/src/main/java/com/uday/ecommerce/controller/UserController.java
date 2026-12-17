package com.uday.ecommerce.controller;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uday.ecommerce.dto.UserResponseDTO;
import com.uday.ecommerce.dto.UserUpdateRequestDTO;
import com.uday.ecommerce.service.UserService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getMyProfile(Principal principal) {
        UserResponseDTO response = userService.getUserProfile(principal.getName());
        return  ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    public  ResponseEntity<UserResponseDTO> updateMyProfile(
        Principal principal,
        @Valid @RequestBody UserUpdateRequestDTO dto) {
            
            UserResponseDTO response =
            userService.updateUserProfile(
                principal.getName(),dto
            );
             return ResponseEntity.ok(response);
        }

        //Deleting  a User bY ID



      //controller to delete customer own account

      @DeleteMapping("/me")

      public ResponseEntity<Void> deleteMyAccount(Principal principal) {
        userService.deleteMyAccount(principal.getName());
        return ResponseEntity.noContent().build();
      }
       
    
    
}
