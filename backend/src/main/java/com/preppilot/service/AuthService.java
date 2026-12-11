package com.preppilot.service;

import com.preppilot.dto.AuthRequest;
import com.preppilot.dto.AuthResponse;
import com.preppilot.dto.RegisterRequest;
import com.preppilot.entity.ScheduledTask;
import com.preppilot.entity.User;
import com.preppilot.exception.BadRequestException;
import com.preppilot.exception.ResourceNotFoundException;
import com.preppilot.repository.ScheduledTaskRepository;
import com.preppilot.repository.UserRepository;
import com.preppilot.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final ScheduledTaskRepository scheduledTaskRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       ScheduledTaskRepository scheduledTaskRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.scheduledTaskRepository = scheduledTaskRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email is already registered");
        }
        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setTargetRole(request.targetRole() != null && !request.targetRole().isBlank() ? request.targetRole() : "Software Engineer");
        user.setTargetCompanies(request.targetCompanies() != null && !request.targetCompanies().isBlank() ? request.targetCompanies() : "Google, Microsoft, Amazon");
        user.setExperienceLevel(request.experienceLevel() != null && !request.experienceLevel().isBlank() ? request.experienceLevel() : "Final Year Student");
        user.setWeeklyHours(request.weeklyHours() != null ? request.weeklyHours() : 15);
        user.setPreferredPace("BALANCED");
        user.setMemoryEnabled(true);
        user = userRepository.save(user);

        // Create default background tasks for new user
        ScheduledTask dailyReminder = new ScheduledTask();
        dailyReminder.setUserId(user.getId());
        dailyReminder.setTaskName("Daily Prep & DSA Reminder");
        dailyReminder.setTaskType("DAILY_REMINDER");
        dailyReminder.setCronExpression("0 0 9 * * *");
        dailyReminder.setStatus("ACTIVE");
        dailyReminder.setNextRunAt(java.time.Instant.now().plusSeconds(86400));
        dailyReminder.setLastMessage("Initialized for new student");
        scheduledTaskRepository.save(dailyReminder);

        String token = jwtUtil.generateToken(user.getEmail());
        return toAuthResponse(token, user);
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String token = jwtUtil.generateToken(user.getEmail());
        return toAuthResponse(token, user);
    }

    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    public AuthResponse updateUser(User user) {
        User saved = userRepository.save(user);
        return toAuthResponse(null, saved);
    }

    public AuthResponse toAuthResponse(String token, User user) {
        return new AuthResponse(
                token,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getTargetRole(),
                user.getTargetCompanies(),
                user.getExperienceLevel(),
                user.getWeeklyHours(),
                user.getPreferredPace(),
                user.getMemoryEnabled()
        );
    }
}
