package rapha.dev.java_app.config;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.PropertyCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import rapha.dev.java_app.validation.ValidationPatterns;

/**
 * Replaces springdoc's auto-generated regex-matching sample strings (garbled text in Swagger UI)
 * with readable, realistic example values.
 */
@Configuration
public class SwaggerSchemaConfig {

    @Bean
    public PropertyCustomizer swaggerExampleCustomizer() {
        return (Schema property, AnnotatedType type) -> {
            String field = type.getPropertyName();

            Object example = resolveExample(field, property.getPattern());
            if (example != null) {
                property.setExample(example);
            }

            // Hide raw regex in Swagger — validation still enforced by @Pattern on the server.
            if (property.getPattern() != null) {
                property.setPattern(null);
            }

            return property;
        };
    }

    private static Object resolveExample(String field, String pattern) {
        if (field != null) {
            Object byField = exampleForField(field);
            if (byField != null) {
                return byField;
            }
        }

        if (pattern == null) {
            return null;
        }

        if (ValidationPatterns.PERSON_NAME.equals(pattern)) {
            return "Jean";
        }
        if (ValidationPatterns.NATIONAL_ID.equals(pattern)) {
            return "1199887766554433";
        }
        if (ValidationPatterns.PHONE_NUMBER.equals(pattern)) {
            return "+250788123456";
        }
        if (ValidationPatterns.PASSWORD.equals(pattern)) {
            return "SecurePass1";
        }
        if (ValidationPatterns.SAFE_ADDRESS.equals(pattern)) {
            return "KG 15 Ave, Kigali, Rwanda";
        }
        if (ValidationPatterns.OTP.equals(pattern)) {
            return "482916";
        }
        if (ValidationPatterns.METER_NUMBER.equals(pattern)) {
            return "WTR-001-2026";
        }
        if (ValidationPatterns.TRANSACTION_REFERENCE.equals(pattern)) {
            return "MM-20260515-001";
        }

        return null;
    }

    private static Object exampleForField(String field) {
        return switch (field) {
            case "firstName" -> "Jean";
            case "lastName" -> "Uwimana";
            case "fullName" -> "Jean Uwimana";
            case "email" -> "customer@example.com";
            case "phoneNumber" -> "+250788123456";
            case "password", "currentPassword", "newPassword" -> "SecurePass1";
            case "nationalId" -> "1199887766554433";
            case "address" -> "KG 15 Ave, Kigali, Rwanda";
            case "otp" -> "482916";
            case "refreshToken" -> "eyJhbGciOiJIUzI1NiJ9.example.refresh.token";
            case "billReference" -> "BILL-2026-00001";
            case "meterNumber" -> "WTR-001-2026";
            case "tariffName" -> "Water Flat Rate 2026";
            case "transactionReference" -> "MM-20260515-001";
            case "meterId", "readingId", "customerId", "userId", "dueDays" -> 1;
            case "fixedCharge" -> 1500;
            case "vatPercentage" -> 18;
            case "penaltyPercentage" -> 5;
            case "flatRatePerUnit" -> 350;
            case "amountPaid" -> 15000;
            case "currentReading" -> 1250.5;
            case "minUnit" -> 0;
            case "maxUnit" -> 50;
            case "ratePerUnit" -> 120;
            case "role" -> "ROLE_OPERATOR";
            case "status" -> "ACTIVE";
            case "meterType" -> "WATER";
            case "tariffType" -> "FLAT_RATE";
            case "paymentMethod" -> "MOBILE_MONEY";
            case "installationDate", "readingDate", "paymentDate", "effectiveFrom" -> "2026-01-15";
            default -> null;
        };
    }
}
