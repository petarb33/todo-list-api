package com.petarb.todolist.services;

import com.petarb.todolist.dto.AuthResponse;
import com.petarb.todolist.dto.LoginRequest;
import com.petarb.todolist.dto.RegisterRequest;
import com.petarb.todolist.exceptions.EmailAlreadyExistsException;
import com.petarb.todolist.models.AppUser;
import com.petarb.todolist.repositories.AppUserRepository;
import com.petarb.todolist.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_hashesPassword_savesUser_andReturnsToken() {
        RegisterRequest request = new RegisterRequest("new@example.com", "password123");
        when(appUserRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("HASHED");
        when(jwtService.generateToken("new@example.com", "USER")).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.email()).isEqualTo("new@example.com");
        assertThat(response.role()).isEqualTo("USER");

        ArgumentCaptor<AppUser> saved = ArgumentCaptor.forClass(AppUser.class);
        verify(appUserRepository).save(saved.capture());
        assertThat(saved.getValue().getEmail()).isEqualTo("new@example.com");
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("HASHED");
        assertThat(saved.getValue().getRole()).isEqualTo("USER");
    }

    @Test
    void register_whenEmailExists_throws_andDoesNotSave() {
        RegisterRequest request = new RegisterRequest("dup@example.com", "password123");
        when(appUserRepository.existsByEmail("dup@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verify(appUserRepository, never()).save(any(AppUser.class));
    }

    @Test
    void login_whenCredentialsValid_returnsToken() {
        LoginRequest request = new LoginRequest("alice@example.com", "password123");
        Authentication auth =
                new UsernamePasswordAuthenticationToken("alice@example.com", "password123");
        when(authenticationManager.authenticate(any())).thenReturn(auth);

        AppUser user = new AppUser();
        user.setId(1L);
        user.setEmail("alice@example.com");
        user.setRole("USER");
        when(appUserRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken("alice@example.com", "USER")).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.email()).isEqualTo("alice@example.com");
    }

    @Test
    void login_whenBadCredentials_propagatesException() {
        LoginRequest request = new LoginRequest("alice@example.com", "wrong");
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("bad"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);

        verify(jwtService, never()).generateToken(any(), any());
    }
}