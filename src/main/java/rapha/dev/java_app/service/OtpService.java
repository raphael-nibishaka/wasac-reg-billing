package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.domain.entity.UserOtp;
import rapha.dev.java_app.domain.enums.OtpPurpose;
import rapha.dev.java_app.domain.repository.UserOtpRepository;
import rapha.dev.java_app.exception.BusinessRuleException;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class OtpService {

    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRY_MINUTES = 10;

    private final UserOtpRepository userOtpRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public void issueOtp(User user, OtpPurpose purpose) {
        userOtpRepository.invalidateAllByUserIdAndPurpose(user.getId(), purpose);

        String otpCode = generateOtpCode();
        UserOtp otpRecord = UserOtp.builder()
                .user(user)
                .otpHash(passwordEncoder.encode(otpCode))
                .expiresAt(Instant.now().plus(OTP_EXPIRY_MINUTES, ChronoUnit.MINUTES))
                .purpose(purpose)
                .used(false)
                .build();
        userOtpRepository.save(otpRecord);

        if (purpose == OtpPurpose.EMAIL_VERIFICATION) {
            emailService.sendEmailVerificationOtp(user.getEmail(), otpCode, OTP_EXPIRY_MINUTES);
        } else {
            emailService.sendPasswordResetOtp(user.getEmail(), otpCode, OTP_EXPIRY_MINUTES);
        }
    }

    @Transactional
    public void validateOtp(User user, String otpCode, OtpPurpose purpose) {
        UserOtp activeOtp = userOtpRepository
                .findActiveByUserIdAndPurpose(user.getId(), purpose, Instant.now()).stream()
                .filter(record -> passwordEncoder.matches(otpCode, record.getOtpHash()))
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException(resolveInvalidOtpMessage(purpose)));

        activeOtp.setUsed(true);
        userOtpRepository.save(activeOtp);
        userOtpRepository.invalidateAllByUserIdAndPurpose(user.getId(), purpose);
    }

    private String resolveInvalidOtpMessage(OtpPurpose purpose) {
        return purpose == OtpPurpose.EMAIL_VERIFICATION
                ? "Invalid email or verification code"
                : "Invalid email or OTP";
    }

    private String generateOtpCode() {
        int upperBound = (int) Math.pow(10, OTP_LENGTH);
        int lowerBound = (int) Math.pow(10, OTP_LENGTH - 1);
        return String.valueOf(lowerBound + secureRandom.nextInt(upperBound - lowerBound));
    }
}
