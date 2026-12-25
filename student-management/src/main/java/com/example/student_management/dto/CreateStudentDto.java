package com.example.student_management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateStudentDto {

    @NotBlank(message = "Name cannot be blank")
    private String name;

    @Positive(message = "Age must be positive")
    private Integer age;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Department cannot be blank")
    private String department;

}