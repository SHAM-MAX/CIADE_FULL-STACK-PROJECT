package com.cms.controller;

import com.cms.dto.ApiResponse;
import com.cms.dto.ApiResponses;
import com.cms.dto.UserProfileResponse;
import com.cms.exception.ResourceNotFoundException;
import com.cms.model.User;
import com.cms.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user/profile")
@Validated
public class UserProfileController {

    private final UserRepository userRepository;

    public UserProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    @Operation(summary = "Get authenticated user profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(Authentication authentication) {
        User user = findAuthenticatedUser(authentication);
        UserProfileResponse response = new UserProfileResponse(user.getName(), user.getEmail(), user.getBio());
        return ApiResponses.ok("Profile retrieved", response);
    }

    @PutMapping
    @Operation(summary = "Update authenticated username")
    public ResponseEntity<ApiResponse<Void>> updateProfile(
            @RequestParam @NotBlank @Size(max = 100) String username,
            Authentication authentication
    ) {
        User user = findAuthenticatedUser(authentication);
        user.setUsername(username);
        userRepository.save(user);

        return ApiResponses.ok("Profile updated");
    }

    private User findAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .or(() -> userRepository.findByUsername(authentication.getName()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
