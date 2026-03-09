package be.kdg.konnectandgo.controller.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record RegisterUserRequest(


        @NotBlank
        String firstName,

        @NotBlank
        String lastName,

        LocalDate birthday,

        @NotBlank
        @Email
        String email,

        String program,

        @NotBlank
        @Size(min = 8, max = 100)
        String password,

        @NotBlank
        String confirmPassword
) {
}
