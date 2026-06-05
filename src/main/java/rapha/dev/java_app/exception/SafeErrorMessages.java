package rapha.dev.java_app.exception;

public final class SafeErrorMessages {

    public static final String NOT_FOUND = "The requested resource was not found.";
    public static final String BAD_REQUEST = "The request could not be processed.";
    public static final String VALIDATION_FAILED = "Validation failed.";
    public static final String INVALID_CREDENTIALS = "Invalid email or password.";
    public static final String AUTHENTICATION_REQUIRED = "Authentication is required.";
    public static final String ACCESS_DENIED = "Access denied.";
    public static final String INTERNAL_ERROR = "An unexpected error occurred. Please try again later.";
    public static final String DATA_CONFLICT = "The request conflicts with existing data.";
    public static final String DATA_INTEGRITY = "The request could not be completed due to a data constraint.";
    public static final String MALFORMED_REQUEST = "The request body is invalid or malformed.";
    public static final String INVALID_PARAMETER = "One or more request parameters are invalid.";

    private SafeErrorMessages() {
    }
}
