package be.kdg.konnectandgo.domain;

public enum BugCategory {
    UI_UX("User Interface / Design"),
    PERFORMANCE("Performance Issue"),
    CRASH("App Crash / Error"),
    FEATURE_NOT_WORKING("Feature Not Working"),
    DATA_SYNC("Data Sync Issue"),
    LOCATION_MAPPING("Location / Mapping Issue"),
    AUTHENTICATION("Authentication / Login Issue"),
    OTHER("Other");

    private final String displayName;

    BugCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
