package com.portal.grant.utils;

import com.portal.grant.models.Role;
import com.portal.grant.models.User;
import com.portal.grant.repositories.RoleRepository;
import com.portal.grant.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DatabaseSeederTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DatabaseSeeder databaseSeeder;

    @Test
    public void testRunSeedsSuccessfully() throws Exception {
        // Mock Roles not existing initially
        when(roleRepository.findByName(anyString())).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock Admin User not existing initially
        when(userRepository.existsByEmail("admin@grantportal.com")).thenReturn(false);
        when(passwordEncoder.encode("AdminPassword123!")).thenReturn("encodedPassword");

        // Mock roles lookup for seeder admin setup
        Role adminRole = new Role("ADMIN");
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(adminRole));

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        databaseSeeder.run();

        verify(roleRepository, times(4)).findByName(anyString());
        verify(userRepository).save(any(User.class));
    }

    @Test
    public void testRunNoSeedingNeeded() throws Exception {
        // Mock Roles already existing
        Role adminRole = new Role("ADMIN");
        Role grantorRole = new Role("GRANTOR");
        Role granteeRole = new Role("GRANTEE");

        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(adminRole));
        when(roleRepository.findByName("GRANTOR")).thenReturn(Optional.of(grantorRole));
        when(roleRepository.findByName("GRANTEE")).thenReturn(Optional.of(granteeRole));

        // Mock Admin User already existing
        when(userRepository.existsByEmail("admin@grantportal.com")).thenReturn(true);

        databaseSeeder.run();

        verify(roleRepository, never()).save(any(Role.class));
        verify(userRepository, never()).save(any(User.class));
    }
}
