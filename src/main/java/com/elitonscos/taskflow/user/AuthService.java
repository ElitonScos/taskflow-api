package com.elitonscos.taskflow.user;

import com.elitonscos.taskflow.dto.AuthResponse;
import com.elitonscos.taskflow.dto.LoginRequest;
import com.elitonscos.taskflow.dto.RegisterRequest;
import com.elitonscos.taskflow.dto.UserResponse;
import com.elitonscos.taskflow.exception.ApiException;
import com.elitonscos.taskflow.security.CustomUserDetails;
import com.elitonscos.taskflow.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        User user = new User(request.email(), request.displayName(), passwordEncoder.encode(request.password()));
        userRepository.save(user);

        String token = jwtService.generateToken(new CustomUserDetails(user));
        return new AuthResponse(token, UserResponse.from(user));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository
                .findByEmail(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        String token = jwtService.generateToken(new CustomUserDetails(user));
        return new AuthResponse(token, UserResponse.from(user));
    }
}
