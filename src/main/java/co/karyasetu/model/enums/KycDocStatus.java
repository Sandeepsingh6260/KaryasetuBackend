package co.karyasetu.model.enums;

public enum KycDocStatus {
    PENDING,
    UPLOADED,
    VERIFIED,
    REJECTED;

    public static KycDocStatus fromString(String raw) {
        if (raw == null) return PENDING;
        return valueOf(raw.trim().toUpperCase());
    }
}
