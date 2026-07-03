package com.portal.grant.services;

import com.portal.grant.models.Role;
import com.portal.grant.models.User;
import com.portal.grant.repositories.RoleRepository;
import com.portal.grant.repositories.UserRepository;
import com.portal.grant.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    private Role granteeRole;

    @BeforeEach
    public void setup() {
        granteeRole = new Role("GRANTEE");
    }

    @Test
    public void testRegisterUserSuccess() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(roleRepository.findByName("GRANTEE")).thenReturn(Optional.of(granteeRole));
        
        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName("John");
        savedUser.setEmail("john@example.com");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = authService.registerUser("John", "john@example.com", "password");

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("john@example.com", result.getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test
    public void testRegisterUserDuplicateEmail() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> {
            authService.registerUser("John", "john@example.com", "password");
        });
    }

    @Test
    public void testRegisterUserRoleNotFound() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(roleRepository.findByName("GRANTEE")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            authService.registerUser("John", "john@example.com", "password");
        });
    }

    @Test
    public void testLoginUserSuccess() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setPasswordHash("encodedPassword");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(tokenProvider.generateToken(user)).thenReturn("jwt-token");

        String token = authService.loginUser("john@example.com", "password");

        assertEquals("jwt-token", token);
    }

    @Test
    public void testLoginUserInvalidEmail() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            authService.loginUser("john@example.com", "password");
        });
    }

    @Test
    public void testLoginUserWrongPassword() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setPasswordHash("encodedPassword");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            authService.loginUser("john@example.com", "wrongpassword");
        });
    }

    @Test
    public void testHandleOAuthLoginExistingUser() {
        User user = new User();
        user.setEmail("john@example.com");

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(tokenProvider.generateToken(user)).thenReturn("jwt-token");

        String token = authService.handleOAuthLogin("google", "12345", "john@example.com", "John");

        assertEquals("jwt-token", token);
        assertEquals("google", user.getOauthProvider());
        assertEquals("12345", user.getOauthId());
    }

    @Test
    public void testHandleOAuthLoginNewUser() {
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(roleRepository.findByName("GRANTEE")).thenReturn(Optional.of(granteeRole));

        User user = new User();
        user.setEmail("john@example.com");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(tokenProvider.generateToken(any(User.class))).thenReturn("jwt-token");

        String token = authService.handleOAuthLogin("google", "12345", "john@example.com", "John");

        assertEquals("jwt-token", token);
    }
}
