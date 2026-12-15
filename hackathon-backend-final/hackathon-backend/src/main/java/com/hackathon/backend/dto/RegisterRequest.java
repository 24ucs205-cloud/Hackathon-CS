package com.hackathon.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Participant 1 name is required")
    private String participant1;

    @NotBlank(message = "Participant 1 register number is required")
    private String registerNumber1;

    private String year1;

    @NotBlank(message = "Participant 1 email is required")
    @Email(message = "Enter a valid participant 1 email")
    private String email1;

    private String phone1;

    @NotBlank(message = "Participant 2 name is required")
    private String participant2;

    @NotBlank(message = "Participant 2 register number is required")
    private String registerNumber2;

    private String year2;

    @NotBlank(message = "Participant 2 email is required")
    @Email(message = "Enter a valid participant 2 email")
    private String email2;

    private String phone2;

    private String department;

    @NotBlank(message = "Team name is required")
    private String teamName;

    // FRONTEND SENDS password1
    @NotBlank(message = "Password is required")
    private String password1;

    // AuthService uses request.getPassword()
    public String getPassword() {
        return password1;
    }

    public void setPassword(String password) {
        this.password1 = password;
    }
}