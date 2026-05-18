package be.kdg.konnectandgo.controller.api.dto;

import java.time.LocalDateTime;

public record MemberDto(
        Long userId,
        String firstName,
        String lastName,
        String email,
        boolean isAdmin,
        LocalDateTime lastReadAt
) {
}
