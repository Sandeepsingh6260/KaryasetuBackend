package co.karyasetu.service;

import co.karyasetu.dto.request.LoginRequest;
import co.karyasetu.dto.request.RegisterRequest;
import co.karyasetu.dto.response.AuthResponse;
import co.karyasetu.dto.response.UserResponse;
import co.karyasetu.model.UserAccount;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse currentUser(UserAccount user);
}
