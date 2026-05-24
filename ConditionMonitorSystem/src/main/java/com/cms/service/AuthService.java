package com.cms.service;

import com.cms.dto.ForgotPasswordRequest;
import com.cms.dto.LoginRequest;
import com.cms.dto.LoginResponse;
import com.cms.dto.ResetPasswordRequest;
import com.cms.dto.VerifyOtpRequest;
import com.cms.model.PasswordResetToken;
import com.cms.model.User;
import com.cms.repository.PasswordResetTokenRepository;
import com.cms.repository.UserRepository;
import com.cms.security.AppRole;
import com.cms.security.JwtUtil;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private static final int OTP_BOUND = 1_000_000;
    private static final int OTP_TTL_MINUTES = 10;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final AuditTrailService auditTrailService;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserRepository userRepository,
            PasswordResetTokenRepository resetTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            EmailService emailService,
            AuditTrailService auditTrailService
    ) {
        this.userRepository = userRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
        this.auditTrailService = auditTrailService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            auditTrailService.record("LOGIN_FAILED", email, "Failed login attempt");
            throw new BadCredentialsException("Invalid email or password");
        }

        List<String> roles = user.getRoles().stream()
                .map(role -> AppRole.fromName(role.getName()).name())
                .toList();
        Long companyId = user.getCompany() == null ? null : user.getCompany().getId();
        String companyName = user.getCompany() == null ? null : user.getCompany().getName();
        if (user.getPasswordChangedAt() == null) {
            user.setPasswordChangedAt(LocalDateTime.now());
            userRepository.save(user);
        }
        String accessToken = jwtUtil.generateToken(user.getEmail(), roles, companyId, user.getPasswordChangedAt());
        auditTrailService.record("LOGIN_SUCCESS", user.getEmail(), "User authenticated roles=" + roles);

        return new LoginResponse(accessToken, roles, companyId, companyName);
    }

    @Transactional
    public void requestPasswordReset(ForgotPasswordRequest request) {
        String email = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            auditTrailService.record("PASSWORD_RESET_REQUEST_UNKNOWN_EMAIL", email, "Password reset requested for unknown email");
            return;
        }

        String otp = "%06d".formatted(secureRandom.nextInt(OTP_BOUND));
        invalidateActiveTokens(user);
        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setTokenHash(passwordEncoder.encode(otp));
        token.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_TTL_MINUTES));
        resetTokenRepository.save(token);

        emailService.sendPasswordResetOtp(user.getEmail(), otp);
        auditTrailService.record("PASSWORD_RESET_REQUESTED", user.getEmail(), "Password reset OTP generated");
    }

    @Transactional
    public void verifyOtp(VerifyOtpRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.getEmail()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid OTP"));
        activeToken(user, request.getOtp());
        auditTrailService.record("PASSWORD_RESET_OTP_VERIFIED", user.getEmail(), "Password reset OTP verified");
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.getEmail()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid OTP"));
        PasswordResetToken token = activeToken(user, request.getOtp());
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        token.setUsedAt(LocalDateTime.now());
        userRepository.save(user);
        resetTokenRepository.save(token);
        auditTrailService.record("PASSWORD_RESET_COMPLETED", user.getEmail(), "Password changed via reset flow");
    }

    private PasswordResetToken activeToken(User user, String otp) {
        LocalDateTime now = LocalDateTime.now();
        return resetTokenRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .filter(token -> token.isActive(now))
                .filter(token -> passwordEncoder.matches(otp, token.getTokenHash()))
                .findFirst()
                .orElseThrow(() -> {
                    auditTrailService.record("PASSWORD_RESET_OTP_FAILED", user.getEmail(), "Invalid or expired OTP");
                    return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired OTP");
                });
    }

    private void invalidateActiveTokens(User user) {
        LocalDateTime now = LocalDateTime.now();
        List<PasswordResetToken> activeTokens = resetTokenRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .filter(token -> token.isActive(now))
                .toList();
        activeTokens.forEach(token -> token.setUsedAt(now));
        resetTokenRepository.saveAll(activeTokens);
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
