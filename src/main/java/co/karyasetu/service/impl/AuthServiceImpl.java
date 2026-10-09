package co.karyasetu.service.impl;

import co.karyasetu.dto.request.LoginRequest;
import co.karyasetu.dto.request.RegisterRequest;
import co.karyasetu.dto.response.AuthResponse;
import co.karyasetu.dto.response.UserResponse;
import co.karyasetu.exception.ResourceAlreadyExistException;
import co.karyasetu.exception.UnauthorizedException;
import co.karyasetu.mapper.UserMapper;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.enums.UserRole;
import co.karyasetu.repository.UserRepository;
import co.karyasetu.security.JwtService;
import co.karyasetu.service.AuthService;
import co.karyasetu.service.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final MailService mailService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResourceAlreadyExistException("Ye email pehle se registered hai");
        }

        UserRole role = request.getRole() != null ? request.getRole() : UserRole.LABOUR;
        if (role == UserRole.ADMIN) {
            role = UserRole.LABOUR; // Self-signup se ADMIN generate nahi hone denge
        }

        UserAccount user = UserAccount.builder()
            .email(email)
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .fullName(request.getFullName().trim())
            .role(role)
            .build();

        user = userRepository.save(user);
        log.info("New user registered successfully id={} email={} role={}", user.getId(), user.getEmail(), user.getRole());

        mailService.sendWelcomeEmail(user.getEmail(), user.getFullName());

        return buildAuthResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        UserAccount user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
            .filter(candidate -> passwordEncoder.matches(request.getPassword(), candidate.getPasswordHash()))
            .orElseThrow(() -> new UnauthorizedException("Email ya password galat hai"));

        log.info("User logged in successfully id={} email={}", user.getId(), user.getEmail());
        return buildAuthResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse currentUser(UserAccount user) {
        if (user == null) {
            throw new UnauthorizedException("Login zaroori hai");
        }
        return userMapper.toUserResponse(user);
    }

    private AuthResponse buildAuthResponse(UserAccount user) {
        String token = jwtService.issue(user.getId(), user.getEmail(), user.getRole().name());
        return AuthResponse.builder()
            .token(token)
            .user(userMapper.toUserResponse(user))
            .build();
    }
}
