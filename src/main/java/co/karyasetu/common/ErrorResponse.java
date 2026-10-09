package co.karyasetu.common;

import java.time.Instant;

/** Standard error body — GlobalExceptionHandler hi ise banata hai. */
public record ErrorResponse(
    boolean success,
    String message,
    int status,
    String path,
    Instant timestamp
) {

    public static ErrorResponse of(String message, int status, String path) {
        return new ErrorResponse(false, message, status, path, Instant.now());
    }
}
