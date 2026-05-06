package be.kdg.konnectandgo.controller.api.dto;

public record MemberDto(
        Long userId,
        String firstName,
        String lastName,
        String email,
        boolean isAdmin
) {
}
