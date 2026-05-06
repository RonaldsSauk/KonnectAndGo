package be.kdg.konnectandgo.controller.api.dto;

public record ChatInfoDto(
        boolean isDirect,
        int memberCount
) {
}
