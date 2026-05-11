package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.OccupancyLevel;
import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.VehicleType;

public record CreateGroupRequest(
        Long startEventId,
        String startAddress,
        Double startLatitude,
        Double startLongitude,
        Long destEventId,
        String destAddress,
        Double destLatitude,
        Double destLongitude,
        TransportType transport,
        Integer availableSeats,
        String departureTime,
        String notes,
        VehicleType vehicleType,
        OccupancyLevel occupancyLevel
) {
}
