package co.karyasetu.model.enums;

public enum BookingStatus {
    REQUESTED,
    ACCEPTED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    DISPUTED;

    public static BookingStatus fromString(String val) {
        if (val == null) return REQUESTED;
        try {
            return BookingStatus.valueOf(val.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return REQUESTED;
        }
    }
}
