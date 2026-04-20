package be.kdg.konnectandgo.controller.api.dto;

public record GeocodeResponse(
        boolean valid,
        String address,
        Double latitude,
        Double longitude,
        String message
) {
    public static GeocodeResponse ok(String address, double latitude, double longitude) {
        return new GeocodeResponse(true, address, latitude, longitude, "Address resolved");
    }

    public static GeocodeResponse invalid(String message) {
        return new GeocodeResponse(false, null, null, null, message);
    }
}
