package com.uday.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserUpdateRequestDTO {

    @NotBlank(message = "Name is Required")
    @Size(max=100,message="Name cannot exceeed 100 characters")
    private String name;

    public UserUpdateRequestDTO(){

    }

    public UserUpdateRequestDTO(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
    public void SetName(String name) {
        this.name  = name;
    }
}