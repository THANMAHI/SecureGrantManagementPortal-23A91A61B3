package com.portal.grant.services;

import com.portal.grant.models.Role;
import com.portal.grant.models.User;
import com.portal.grant.repositories.RoleRepository;
import com.portal.grant.repositories.UserRepository;
import com.portal.grant.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Transactional
    public User registerUser(String name, String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already in use");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));

        // Assign default role GRANTEE
        Role granteeRole = roleRepository.findByName("GRANTEE")
                .orElseThrow(() -> new RuntimeException("Default role GRANTEE not found"));
        user.setRoles(Collections.singleton(granteeRole));

        return userRepository.save(user);
    }

    public String loginUser(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return tokenProvider.generateToken(user);
    }

    @Transactional
    public String handleOAuthLogin(String provider, String oauthId, String email, String name) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        User user;

        if (userOpt.isPresent()) {
            user = userOpt.get();
            // If OAuth details aren't linked yet, link them
            if (user.getOauthProvider() == null) {
                user.setOauthProvider(provider);
                user.setOauthId(oauthId);
                user = userRepository.save(user);
            }
        } else {
            user = new User();
            user.setEmail(email);
            user.setName(name);
            user.setOauthProvider(provider);
            user.setOauthId(oauthId);

            Role granteeRole = roleRepository.findByName("GRANTEE")
                    .orElseThrow(() -> new RuntimeException("Default role GRANTEE not found"));
            user.setRoles(Collections.singleton(granteeRole));

            user = userRepository.save(user);
        }

        return tokenProvider.generateToken(user);
    }
}
