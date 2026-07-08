package com.stockanalyzer.service;

import com.stockanalyzer.dao.UserDao;
import com.stockanalyzer.dto.ChangePasswordRequest;
import com.stockanalyzer.dto.MessageResponse;
import com.stockanalyzer.dto.ProfileResponse;
import com.stockanalyzer.exception.BadRequestException;
import com.stockanalyzer.exception.ResourceNotFoundException;
import com.stockanalyzer.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class ProfileService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public ProfileService(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    public ProfileResponse getProfile() {
        User user = getCurrentUser();
        return toProfileResponse(user);
    }

    @Transactional
    public MessageResponse changePassword(ChangePasswordRequest request) {
        User user = getCurrentUser();

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        userDao.updatePassword(user.getId(), passwordEncoder.encode(request.getNewPassword()));
        return new MessageResponse("Password changed successfully");
    }

    @Transactional
    public ProfileResponse uploadProfilePic(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Profile picture file is required");
        }

        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase();
        }

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Only JPG, PNG, GIF, and WEBP images are allowed");
        }

        User user = getCurrentUser();

        try {
            Path profileDir = Paths.get(uploadDir, "profiles");
            Files.createDirectories(profileDir);

            String filename = "user_" + user.getId() + "_" + UUID.randomUUID() + "." + extension;
            Path target = profileDir.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            if (user.getProfilePic() != null) {
                try {
                    Path oldFile = Paths.get(user.getProfilePic());
                    Files.deleteIfExists(oldFile);
                } catch (Exception ignored) {
                }
            }

            user.setProfilePic(target.toString().replace("\\", "/"));
            userDao.save(user);

            return toProfileResponse(user);
        } catch (IOException e) {
            throw new BadRequestException("Failed to upload profile picture: " + e.getMessage());
        }
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userDao.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ProfileResponse toProfileResponse(User user) {
        ProfileResponse response = new ProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setFullName(user.getFullName());
        response.setProfilePic(buildProfilePicUrl(user.getProfilePic()));
        response.setRole(user.getRole());
        return response;
    }

    public static String buildProfilePicUrl(String profilePic) {
        if (profilePic == null || profilePic.isBlank()) {
            return null;
        }
        String filename = Paths.get(profilePic).getFileName().toString();
        return "/api/uploads/profiles/" + filename;
    }
}
