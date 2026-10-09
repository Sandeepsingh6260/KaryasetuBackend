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
import co.karyasetu.service.MailService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private MailService mailService;

    @InjectMocks
    private AuthServiceImpl authService;

    private UserAccount mockUser;
    private UserResponse mockUserResponse;

    @BeforeEach
    void setUp() {
        mockUser = UserAccount.builder()
            .id(1L)
            .email("test@karyasetu.co")
            .passwordHash("hashedPass")
            .fullName("Test User")
            .role(UserRole.LABOUR)
            .build();

        mockUserResponse = UserResponse.builder()
            .id(1L)
            .email("test@karyasetu.co")
            .fullName("Test User")
            .role(UserRole.LABOUR)
            .build();
    }

    @Test
    void register_Success() {
        RegisterRequest request = RegisterRequest.builder()
            .email("test@karyasetu.co")
            .password("password123")
            .fullName("Test User")
            .role(UserRole.LABOUR)
            .build();

        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPass");
        when(userRepository.save(any(UserAccount.class))).thenReturn(mockUser);
        when(jwtService.issue(any(), anyString(), anyString())).thenReturn("mockToken");
        when(userMapper.toUserResponse(any(UserAccount.class))).thenReturn(mockUserResponse);

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("mockToken", response.getToken());
        assertEquals("test@karyasetu.co", response.getUser().getEmail());
        verify(mailService).sendWelcomeEmail("test@karyasetu.co", "Test User");
    }

    @Test
    void register_DuplicateEmail_ThrowsException() {
        RegisterRequest request = RegisterRequest.builder()
            .email("test@karyasetu.co")
            .password("password123")
            .fullName("Test User")
            .build();

        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(true);

        assertThrows(ResourceAlreadyExistException.class, () -> authService.register(request));
    }

    @Test
    void login_Success() {
        LoginRequest request = LoginRequest.builder()
            .email("test@karyasetu.co")
            .password("password123")
            .build();

        when(userRepository.findByEmailIgnoreCase("test@karyasetu.co")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("password123", "hashedPass")).thenReturn(true);
        when(jwtService.issue(any(), anyString(), anyString())).thenReturn("mockToken");
        when(userMapper.toUserResponse(mockUser)).thenReturn(mockUserResponse);

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mockToken", response.getToken());
    }

    @Test
    void login_InvalidPassword_ThrowsException() {
        LoginRequest request = LoginRequest.builder()
            .email("test@karyasetu.co")
            .password("wrongpassword")
            .build();

        when(userRepository.findByEmailIgnoreCase("test@karyasetu.co")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("wrongpassword", "hashedPass")).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> authService.login(request));
    }
}
