package be.kdg.konnectandgo.controller.api.dto;

public record UserDto(
        Long userId,
        String firstName,
        String lastName,
        String email
) {
}
