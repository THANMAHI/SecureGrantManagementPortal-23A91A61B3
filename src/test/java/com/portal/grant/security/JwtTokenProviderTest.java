package com.portal.grant.security;

import com.portal.grant.models.Role;
import com.portal.grant.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    @BeforeEach
    public void setUp() {
        // Test secret key (min 64 bytes for HS512)
        String secret = "dGhpcy1pcy1hLXNlY3JldC1rZXktZm9yLWp3dC1zaWduaW5nLXBsZWFzZS1jaGFuZ2UtaXQtaW4tcHJvZHVjdGlvbg==";
        tokenProvider = new JwtTokenProvider(secret, 3600000);
    }

    @Test
    public void testGenerateAndValidateToken() {
        User user = new User();
        user.setId(123L);
        user.setEmail("test@portal.com");
        user.setName("Test User");
        
        Role role = new Role("GRANTEE");
        user.setRoles(Collections.singleton(role));

        String token = tokenProvider.generateToken(user);
        assertNotNull(token);
        assertTrue(tokenProvider.validateToken(token));

        assertEquals(123L, tokenProvider.getUserIdFromJWT(token));
        
        List<String> roles = tokenProvider.getRolesFromJWT(token);
        assertEquals(1, roles.size());
        assertEquals("GRANTEE", roles.get(0));
    }

    @Test
    public void testInvalidToken() {
        assertFalse(tokenProvider.validateToken("invalid-token"));
    }
}
