package com.petarb.todolist.services;

import com.petarb.todolist.dto.AuthResponse;
import com.petarb.todolist.dto.LoginRequest;
import com.petarb.todolist.dto.RegisterRequest;
import com.petarb.todolist.exceptions.EmailAlreadyExistsException;
import com.petarb.todolist.models.AppUser;
import com.petarb.todolist.repositories.AppUserRepository;
import com.petarb.todolist.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /*public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuthenticationManager authenticationManager) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }*/

    public AuthResponse register(RegisterRequest registerRequest) {
        if (appUserRepository.existsByEmail(registerRequest.email())){
            throw new EmailAlreadyExistsException(registerRequest.email());
        }

        AppUser user = new AppUser();
        user.setEmail(registerRequest.email());
        user.setRole("USER");
        user.setCreatedAt(java.time.Instant.now());
        user.setPasswordHash(passwordEncoder.encode(registerRequest.password()));
        appUserRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getEmail(), user.getRole());
    }

    public AuthResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password())
        );

        AppUser user = appUserRepository.findByEmail(loginRequest.email())
                .orElseThrow(() -> new IllegalStateException("User vanished after authentication"));

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getEmail(), user.getRole());
    }
}
