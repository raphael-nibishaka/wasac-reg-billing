package rapha.dev.java_app.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.domain.entity.UserOtp;
import rapha.dev.java_app.domain.enums.OtpPurpose;
import rapha.dev.java_app.domain.repository.UserOtpRepository;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.support.TestFixtures;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OtpServiceTest {

    @Mock
    private UserOtpRepository userOtpRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private OtpService otpService;

    @Test
    void issueOtp_emailVerification_sendsEmail() {
        User user = TestFixtures.customerUser();
        when(passwordEncoder.encode(any())).thenReturn("hashed");

        otpService.issueOtp(user, OtpPurpose.EMAIL_VERIFICATION);

        verify(userOtpRepository).invalidateAllByUserIdAndPurpose(user.getId(), OtpPurpose.EMAIL_VERIFICATION);
        verify(userOtpRepository).save(any(UserOtp.class));
        verify(emailService).sendEmailVerificationOtp(eq(user.getEmail()), any(), eq(10));
    }

    @Test
    void validateOtp_invalidCode() {
        User user = TestFixtures.customerUser();
        UserOtp otpRecord = UserOtp.builder()
                .user(user)
                .otpHash("hashed")
                .expiresAt(Instant.now().plusSeconds(600))
                .purpose(OtpPurpose.PASSWORD_RESET)
                .used(false)
                .build();
        when(userOtpRepository.findActiveByUserIdAndPurpose(
                eq(user.getId()), eq(OtpPurpose.PASSWORD_RESET), any(Instant.class)))
                .thenReturn(List.of(otpRecord));
        when(passwordEncoder.matches("000000", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> otpService.validateOtp(user, "000000", OtpPurpose.PASSWORD_RESET))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Invalid email or OTP");
    }
}
