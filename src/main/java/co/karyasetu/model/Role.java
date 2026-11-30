package co.karyasetu.model;

/** Spring Security authorities "ROLE_" + name() ke roop mein banti hain. */
public enum Role {
    ADMIN,
    LABOUR,
    CUSTOMER;

    /** Frontend/legacy aliases: USER -> CUSTOMER. Unknown -> LABOUR. */
    public static Role from(String raw) {
        if (raw == null || raw.isBlank()) {
            return LABOUR;
        }
        String value = raw.trim().toUpperCase();
        if (value.startsWith("ROLE_")) {
            value = value.substring(5);
        }
        if ("USER".equals(value)) {
            return CUSTOMER;
        }
        try {
            return Role.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return LABOUR;
        }
    }

    public String authority() {
        return "ROLE_" + name();
    }
}
