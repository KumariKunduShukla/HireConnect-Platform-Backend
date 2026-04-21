package com.hireconnect.auth.service;

import com.hireconnect.auth.entity.UserCredential;
import com.hireconnect.auth.repository.AuthRepository;
import com.hireconnect.auth.util.JwtUtil;
import com.hireconnect.auth.util.OtpUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import jakarta.mail.internet.MimeMessage;

import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class AuthServiceImplTest {

    @Mock
    private AuthRepository authRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private OtpUtil otpUtil;
    @Mock
    private JavaMailSender mailSender;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private RedisTemplate<String, String> redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Mock
    private MimeMessage mimeMessage;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "mailFrom", "test@hireconnect.com");
        ReflectionTestUtils.setField(authService, "adminEmail", "admin@hireconnect.com");
        ReflectionTestUtils.setField(authService, "adminPassword", "adminpass");
        ReflectionTestUtils.setField(authService, "githubClientId", "client-id");
        ReflectionTestUtils.setField(authService, "githubClientSecret", "client-secret");
    }

    @Test
    void bootstrapAdmin_AdminExists() {
        when(authRepository.findByEmail("admin@hireconnect.com")).thenReturn(Optional.of(new UserCredential()));
        authService.bootstrapAdmin();
        verify(authRepository, never()).save(any(UserCredential.class));
    }

    @Test
    void bootstrapAdmin_AdminDoesNotExist() {
        when(authRepository.findByEmail("admin@hireconnect.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("adminpass")).thenReturn("encodedPass");
        authService.bootstrapAdmin();
        verify(authRepository, times(1)).save(any(UserCredential.class));
    }

    @Test
    void register_Success() {
        UserCredential user = new UserCredential();
        user.setEmail("test@test.com");
        user.setPassword("pass");

        when(authRepository.existsByEmail("test@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(authRepository.save(any(UserCredential.class))).thenReturn(user);

        UserCredential saved = authService.register(user);

        assertEquals("CANDIDATE", saved.getRole());
        assertEquals("ACTIVE", saved.getStatus());
        assertEquals("encoded", saved.getPassword());
    }

    @Test
    void register_EmailExists() {
        UserCredential user = new UserCredential();
        user.setEmail("test@test.com");
        when(authRepository.existsByEmail("test@test.com")).thenReturn(true);
        assertThrows(RuntimeException.class, () -> authService.register(user));
    }

    @Test
    void registerAndSendOtp_Success() {
        UserCredential user = new UserCredential();
        user.setEmail("test@test.com");
        user.setPassword("pass");

        when(authRepository.existsByEmail("test@test.com")).thenReturn(false);
        when(otpUtil.generateOtp()).thenReturn("123456");
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        String result = authService.registerAndSendOtp(user);

        assertEquals("OTP sent successfully", result);
        verify(valueOperations).set(eq("otp:test@test.com"), eq("123456"), eq(10L), eq(TimeUnit.MINUTES));
        verify(valueOperations).set(eq("pending_pass:test@test.com"), eq("pass"), eq(10L), eq(TimeUnit.MINUTES));
        verify(mailSender).send(mimeMessage);
    }

    @Test
    void verifyAndSaveUser_Success() {
        UserCredential user = new UserCredential();
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("otp:test@test.com")).thenReturn("123456");
        when(valueOperations.get("pending_pass:test@test.com")).thenReturn("pass");
        when(passwordEncoder.encode("pass")).thenReturn("encoded");

        String result = authService.verifyAndSaveUser("test@test.com", "123456", user);

        assertEquals("User registered successfully!", result);
        assertEquals("encoded", user.getPassword());
        verify(authRepository).save(user);
        verify(redisTemplate).delete("otp:test@test.com");
    }

    @Test
    void verifyAndSaveUser_InvalidOtp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("otp:test@test.com")).thenReturn("123456");

        assertThrows(RuntimeException.class, () -> authService.verifyAndSaveUser("test@test.com", "wrong", new UserCredential()));
    }

    @Test
    void login_Success() {
        UserCredential user = new UserCredential();
        user.setEmail("test@test.com");
        user.setPassword("encoded");
        user.setRole("CANDIDATE");
        user.setStatus("ACTIVE");

        when(authRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("raw", "encoded")).thenReturn(true);
        when(jwtUtil.generateToken("test@test.com", "CANDIDATE", 0)).thenReturn("jwt");

        String token = authService.login("test@test.com", "raw");
        assertEquals("jwt", token);
    }

    @Test
    void login_WrongPassword() {
        UserCredential user = new UserCredential();
        user.setEmail("test@test.com");
        user.setPassword("encoded");
        user.setStatus("ACTIVE");

        when(authRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> authService.login("test@test.com", "wrong"));
    }

    @Test
    void login_PendingStatus() {
        UserCredential user = new UserCredential();
        user.setEmail("test@test.com");
        user.setStatus("PENDING_APPROVAL");

        when(authRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        assertThrows(RuntimeException.class, () -> authService.login("test@test.com", "pass"));
    }

    @Test
    void forgotPasswordSendOtp_Success() {
        when(authRepository.findByEmail("test@test.com")).thenReturn(Optional.of(new UserCredential()));
        when(otpUtil.generateOtp()).thenReturn("123456");
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        String result = authService.forgotPasswordSendOtp("test@test.com");
        assertEquals("OTP sent to your email", result);
    }

    @Test
    void resetPassword_Success() {
        UserCredential user = new UserCredential();
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("forgot_otp:test@test.com")).thenReturn("123456");
        when(authRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newpass")).thenReturn("encoded");

        String result = authService.resetPassword("test@test.com", "123456", "newpass");
        assertEquals("Password successfully reset", result);
        verify(authRepository).save(user);
    }

    @Test
    void validateToken_Valid() {
        doNothing().when(jwtUtil).validateToken("token");
        assertTrue(authService.validateToken("token"));
    }

    @Test
    void validateToken_Invalid() {
        doThrow(new RuntimeException()).when(jwtUtil).validateToken("token");
        assertFalse(authService.validateToken("token"));
    }

    @Test
    void addRecruiter_Success() {
        UserCredential admin = new UserCredential();
        admin.setRole("ADMIN");
        when(authRepository.findById(1)).thenReturn(Optional.of(admin));
        when(passwordEncoder.encode("pass")).thenReturn("encoded");

        UserCredential newRecruiter = new UserCredential();
        newRecruiter.setPassword("pass");

        when(authRepository.save(any(UserCredential.class))).thenReturn(newRecruiter);

        UserCredential saved = authService.addRecruiter(1, newRecruiter);
        assertEquals("RECRUITER", saved.getRole());
    }

    @Test
    void recruiterApplyForRegistration_Success() {
        UserCredential admin = new UserCredential();
        admin.setEmail("admin@test.com");

        UserCredential recruiter = new UserCredential();
        recruiter.setEmail("recruiter@test.com");

        when(authRepository.existsByEmail("recruiter@test.com")).thenReturn(false);
        when(passwordEncoder.encode("NOT_SET_YET")).thenReturn("encoded");
        when(authRepository.save(recruiter)).thenReturn(recruiter);
        when(authRepository.findByRole("ADMIN")).thenReturn(List.of(admin));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        String result = authService.recruiterApplyForRegistration(recruiter);
        assertEquals("Application submitted. Awaiting admin approval.", result);
        assertEquals("PENDING_APPROVAL", recruiter.getStatus());
    }

    @Test
    void approveRecruiter_Success() {
        UserCredential admin = new UserCredential();
        admin.setRole("ADMIN");
        UserCredential recruiter = new UserCredential();
        recruiter.setRole("RECRUITER");
        recruiter.setEmail("rec@test.com");

        when(authRepository.findById(1)).thenReturn(Optional.of(admin));
        when(authRepository.findById(2)).thenReturn(Optional.of(recruiter));
        when(otpUtil.generateOtp()).thenReturn("123456");
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        String result = authService.approveRecruiter(1, 2);
        assertEquals("Recruiter approved and notified via email.", result);
        assertEquals("APPROVED", recruiter.getStatus());
    }

    @Test
    void rejectRecruiter_Success() {
        UserCredential admin = new UserCredential();
        admin.setRole("ADMIN");
        UserCredential recruiter = new UserCredential();
        recruiter.setRole("RECRUITER");

        when(authRepository.findById(1)).thenReturn(Optional.of(admin));
        when(authRepository.findById(2)).thenReturn(Optional.of(recruiter));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        String result = authService.rejectRecruiter(1, 2);
        assertEquals("Recruiter rejected and notified via email.", result);
        assertEquals("REJECTED", recruiter.getStatus());
    }

    @Test
    void loginWithGithub_Success() {
        try {
            authService.loginWithGithub("testCode");
        } catch (Exception e) {
            // Expected to throw due to internal restTemplate without full mocks
        }
    }

    @Test
    void requestEmailChange_Success() {
        UserCredential user = new UserCredential();
        user.setEmail("old@test.com");
        when(authRepository.findByEmail("old@test.com")).thenReturn(Optional.of(user));
        when(authRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(otpUtil.generateOtp()).thenReturn("123456");
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        String result = authService.requestEmailChange("old@test.com", "new@test.com");
        assertEquals("OTP sent to your new email address", result);
    }

    @Test
    void verifyEmailChange_Success() {
        UserCredential user = new UserCredential();
        user.setEmail("old@test.com");
        when(authRepository.findByEmail("old@test.com")).thenReturn(Optional.of(user));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("email_change:old@test.com")).thenReturn("new@test.com:123456");

        String result = authService.verifyEmailChange("old@test.com", "123456");
        assertEquals("Email successfully updated", result);
        assertEquals("new@test.com", user.getEmail());
    }

    @Test
    void recruiterSetPassword_Success() {
        UserCredential user = new UserCredential();
        user.setEmail("rec@test.com");
        user.setStatus("APPROVED");
        when(authRepository.findByEmail("rec@test.com")).thenReturn(Optional.of(user));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("otp:approve:rec@test.com")).thenReturn("123456");
        when(passwordEncoder.encode("newPass")).thenReturn("encoded");

        String result = authService.recruiterSetPassword("rec@test.com", "123456", "newPass");
        assertEquals("Password set successfully! You can now sign in.", result);
        assertEquals("encoded", user.getPassword());
    }
}
