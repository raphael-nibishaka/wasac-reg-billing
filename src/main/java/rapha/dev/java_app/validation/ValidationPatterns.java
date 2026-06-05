package rapha.dev.java_app.validation;

// Shared regex patterns for @Pattern validation on request DTOs — keep in sync with test data JSON.
public final class ValidationPatterns {

    public static final String PHONE_NUMBER = "^\\+?[0-9]{10,15}$";
    public static final String PERSON_NAME = "^[\\p{L}\\p{M}'\\-. ]{1,100}$";
    public static final String NATIONAL_ID = "^\\d{16}$";
    public static final String PASSWORD = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,100}$";
    public static final String OTP = "^\\d{6}$";
    public static final String METER_NUMBER = "^[A-Za-z0-9\\-]{3,50}$";
    public static final String TRANSACTION_REFERENCE = "^[A-Za-z0-9\\-_]{0,100}$";
    public static final String SAFE_ADDRESS = "^[\\p{L}\\p{N}\\p{P}\\p{Z}]{5,500}$";

    private ValidationPatterns() {
    }
}
