package be.kdg.konnectandgo.controller.api.dto;

public record MemberWithRatingDto(
        String firstName,
        String lastName,
        String starRating
) {
}
