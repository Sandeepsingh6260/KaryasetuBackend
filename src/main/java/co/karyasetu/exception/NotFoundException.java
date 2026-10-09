package co.karyasetu.exception;

public class NotFoundException extends ResourceNotFoundException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException of(String resource, Object id) {
        return new NotFoundException(resource + " nahi mila (id: " + id + ")");
    }
}
