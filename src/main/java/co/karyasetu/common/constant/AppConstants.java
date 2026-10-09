package co.karyasetu.common.constant;

public final class AppConstants {

    private AppConstants() {
    }

    public static final String ROLE_PREFIX = "ROLE_";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_LABOUR = "ROLE_LABOUR";
    public static final String ROLE_CUSTOMER = "ROLE_CUSTOMER";

    public static final String AUTH_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    public static final String DEFAULT_CATEGORY = "electrician";
    public static final int DEFAULT_SERVICE_RADIUS_KM = 10;
    public static final int DEFAULT_DAILY_RATE = 600;
    public static final int DEFAULT_HALF_DAY_RATE = 350;
    public static final int DEFAULT_VISIT_CHARGE = 100;
}
