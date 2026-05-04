package be.kdg.konnectandgo.controller.api.dto;

import java.time.LocalDate;

public record CompleteProfileRequest(
        LocalDate birthday,
        String program
) {}
