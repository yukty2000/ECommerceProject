package com.interviewprep.ecom_project_be.services;

import com.interviewprep.ecom_project_be.models.*;
import com.interviewprep.ecom_project_be.repositories.RoleRepository;
import com.interviewprep.ecom_project_be.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock RoleRepository roleRepository;
    @Mock PasswordEncoder passwordEncoder;

    @InjectMocks UserService userService;

    private RegisterRequest registerRequest;
    private Role userRole;
    private User savedUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest("johndoe", "john@example.com",
                "password123", "John", "Doe");

        userRole = new Role();
        userRole.setId(1L);
        userRole.setName("ROLE_USER");
        userRole.setPermissions(new HashSet<>());

        savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("johndoe");
        savedUser.setEmail("john@example.com");
        savedUser.setPassword("$2a$10$encoded");
        savedUser.setFirstName("John");
        savedUser.setLastName("Doe");
        savedUser.setEnabled(true);
        savedUser.setRoles(Set.of(userRole));
    }

    // ── registerUser ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("registerUser creates and saves user with encoded password and ROLE_USER")
    void registerUser_success() {
        when(userRepository.existsByUsername("johndoe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = userService.registerUser(registerRequest);

        assertThat(result.getUsername()).isEqualTo("johndoe");
        assertThat(result.getRoles()).anyMatch(r -> r.getName().equals("ROLE_USER"));
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(argThat(u ->
                u.getPassword().equals("$2a$10$encoded") && u.getEnabled()
        ));
    }

    @Test
    @DisplayName("registerUser throws when username already taken")
    void registerUser_throwsWhenUsernameTaken() {
        when(userRepository.existsByUsername("johndoe")).thenReturn(true);

        assertThatThrownBy(() -> userService.registerUser(registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Username already exists");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("registerUser throws when email already taken")
    void registerUser_throwsWhenEmailTaken() {
        when(userRepository.existsByUsername("johndoe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.registerUser(registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already exists");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("registerUser throws when ROLE_USER not found in DB")
    void registerUser_throwsWhenRoleNotFound() {
        when(userRepository.existsByUsername("johndoe")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.registerUser(registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("USER role not found");
    }

    // ── findByUsername ────────────────────────────────────────────────────────

    @Test
    @DisplayName("findByUsername returns user when found")
    void findByUsername_returnsUser() {
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.of(savedUser));

        Optional<User> result = userService.findByUsername("johndoe");

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("john@example.com");
    }

    @Test
    @DisplayName("findByUsername returns empty when not found")
    void findByUsername_returnsEmptyWhenNotFound() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThat(userService.findByUsername("ghost")).isEmpty();
    }

    // ── convertToResponse ─────────────────────────────────────────────────────

    @Test
    @DisplayName("convertToResponse maps all fields correctly without sensitive data")
    void convertToResponse_mapsAllFields() {
        UserResponse response = userService.convertToResponse(savedUser);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("johndoe");
        assertThat(response.getEmail()).isEqualTo("john@example.com");
        assertThat(response.getFullName()).isEqualTo("John Doe");
        assertThat(response.getRoles()).contains("ROLE_USER");
        // Password must not be in the response
        assertThat(response).doesNotHaveToString("encoded");
    }

    // ── updateUser ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateUser updates first and last name")
    void updateUser_updatesName() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User updates = new User();
        updates.setFirstName("Jane");
        updates.setLastName("Smith");

        userService.updateUser(1L, updates);

        assertThat(savedUser.getFirstName()).isEqualTo("Jane");
        assertThat(savedUser.getLastName()).isEqualTo("Smith");
        verify(userRepository).save(savedUser);
    }

    @Test
    @DisplayName("updateUser throws when email is already taken by another user")
    void updateUser_throwsWhenEmailTaken() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        User updates = new User();
        updates.setEmail("taken@example.com");

        assertThatThrownBy(() -> userService.updateUser(1L, updates))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already exists");
    }

    @Test
    @DisplayName("updateUser throws when user id not found")
    void updateUser_throwsWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(99L, new User()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User not found");
    }
}
