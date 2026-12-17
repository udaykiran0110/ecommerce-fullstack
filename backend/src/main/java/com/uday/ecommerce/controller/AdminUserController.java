package com.uday.ecommerce.controller;

import java.security.Principal;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.uday.ecommerce.dto.UserResponseDTO;
import com.uday.ecommerce.service.UserService;


@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {


    private final UserService userService;
    

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }


    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> getAllUsers (
        @RequestParam(defaultValue ="0") int page,
        @RequestParam(defaultValue = "10") int size) {

            if(page<0 || size<1 || size>100) {
                throw new IllegalArgumentException("Invalid Pagination Parameters");

            }

            Page<UserResponseDTO> users = userService.getAllUsers(page, size)  ;
            return ResponseEntity.ok(users);
        }

        //end point to get user by Id

        @GetMapping("/{id}")

        public ResponseEntity<UserResponseDTO> getUserById(
            @PathVariable Long id
        ) {
            UserResponseDTO user = userService.getUserById(id);
              return ResponseEntity.ok(user);
        }

        
        @DeleteMapping("/{id}")
      public ResponseEntity<Void> deleteUser(@PathVariable Long id,Principal principal) {
        userService.deleteUser(id,principal.getName());
        return ResponseEntity.noContent().build();
      }

      
    
}
