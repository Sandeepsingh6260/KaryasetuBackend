package co.karyasetu.model.enums;

public enum KycDocType {
    AADHAAR,
    PAN,
    POLICE,
    POLICE_VERIFICATION,
    SKILL,
    SKILL_CERTIFICATE;

    public static KycDocType fromString(String raw) {
        if (raw == null) return AADHAAR;
        String clean = raw.trim().toUpperCase();
        if ("SKILL_CERTIFICATE".equals(clean)) return SKILL;
        if ("POLICE_VERIFICATION".equals(clean)) return POLICE;
        try {
            return valueOf(clean);
        } catch (Exception e) {
            return AADHAAR;
        }
    }
}
