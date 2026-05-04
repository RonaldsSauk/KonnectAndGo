package be.kdg.konnectandgo.controller.mvc;

public class GroupEndpoint {
    private final Long eventId;
    private final String customLocation;

    private GroupEndpoint(Long eventId, String customLocation) {
        this.eventId = eventId;
        this.customLocation = customLocation;
    }

    public static GroupEndpoint parse(String input) {
        if (input == null || input.isEmpty() || input.isBlank()) {
            return new GroupEndpoint(null, null);
        }

        try {
            Long eventId = Long.parseLong(input);
            return new GroupEndpoint(eventId, null);
        } catch (NumberFormatException e) {
            return new GroupEndpoint(null, input);
        }
    }

    public Long getEventId() {
        return eventId;
    }

    public String getCustomLocation() {
        return customLocation;
    }

    public boolean isEvent() {
        return eventId != null;
    }

    public boolean isCustomLocation() {
        return customLocation != null;
    }

    public boolean isSet() {
        return eventId != null || customLocation != null;
    }

    public boolean isAddressBased() {
        return customLocation != null;
    }
}
