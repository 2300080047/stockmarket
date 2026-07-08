package com.stockanalyzer.service;

import com.stockanalyzer.dao.PasswordResetTokenDao;
import com.stockanalyzer.dao.UserDao;
import com.stockanalyzer.dto.ForgotPasswordRequest;
import com.stockanalyzer.dto.MessageResponse;
import com.stockanalyzer.dto.ResetPasswordRequest;
import com.stockanalyzer.dto.TokenValidationResponse;
import com.stockanalyzer.exception.BadRequestException;
import com.stockanalyzer.model.PasswordResetToken;
import com.stockanalyzer.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordResetService {

    private final UserDao userDao;
    private final PasswordResetTokenDao tokenDao;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Value("${app.reset-token.expiry-minutes:5}")
    private int expiryMinutes;

    public PasswordResetService(UserDao userDao,
                                PasswordResetTokenDao tokenDao,
                                PasswordEncoder passwordEncoder,
                                EmailService emailService) {
        this.userDao = userDao;
        this.tokenDao = tokenDao;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        userDao.findByEmail(request.getEmail()).ifPresent(user -> {
            tokenDao.invalidateAllForUser(user.getId());

            String token = UUID.randomUUID().toString();
            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setUserId(user.getId());
            resetToken.setToken(token);
            resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(expiryMinutes));
            resetToken.setUsed(false);
            resetToken.setCreatedAt(LocalDateTime.now());
            tokenDao.save(resetToken);

            String resetLink = frontendUrl + "/reset-password?token=" + token;
            emailService.sendPasswordResetEmail(user.getEmail(), resetLink);
        });

        return new MessageResponse("If an account exists with that email, a reset link has been sent. The link expires in 5 minutes.");
    }

    public TokenValidationResponse validateToken(String token) {
        PasswordResetToken resetToken = tokenDao.findByToken(token)
                .orElse(null);

        if (resetToken == null || resetToken.isUsed()) {
            return new TokenValidationResponse(false, "Invalid or expired reset link. Please request a new one.", 0);
        }

        if (LocalDateTime.now().isAfter(resetToken.getExpiresAt())) {
            resetToken.setUsed(true);
            tokenDao.save(resetToken);
            return new TokenValidationResponse(false, "Reset link has expired. Please request a new one.", 0);
        }

        long secondsLeft = Duration.between(LocalDateTime.now(), resetToken.getExpiresAt()).getSeconds();
        return new TokenValidationResponse(true, "Token is valid", Math.max(0, secondsLeft));
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = tokenDao.findByToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset link"));

        if (resetToken.isUsed()) {
            throw new BadRequestException("This reset link has already been used");
        }

        if (LocalDateTime.now().isAfter(resetToken.getExpiresAt())) {
            resetToken.setUsed(true);
            tokenDao.save(resetToken);
            throw new BadRequestException("Reset link has expired. Please request a new one.");
        }

        User user = userDao.findById(resetToken.getUserId())
                .orElseThrow(() -> new BadRequestException("User not found"));

        userDao.updatePassword(user.getId(), passwordEncoder.encode(request.getNewPassword()));

        resetToken.setUsed(true);
        tokenDao.save(resetToken);
        tokenDao.invalidateAllForUser(user.getId());

        return new MessageResponse("Password reset successful. You can now sign in.");
    }
}
