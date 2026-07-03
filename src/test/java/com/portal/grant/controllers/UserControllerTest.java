package com.portal.grant.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portal.grant.config.SecurityConfig;
import com.portal.grant.models.Role;
import com.portal.grant.models.User;
import com.portal.grant.repositories.RoleRepository;
import com.portal.grant.repositories.UserRepository;
import com.portal.grant.security.JwtAuthenticationFilter;
import com.portal.grant.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private RoleRepository roleRepository;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testAssignRoleAdminSuccess() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setName("Grantee User");
        user.setEmail("grantee@example.com");

        Role role = new Role("GRANTOR");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(roleRepository.findByName(anyString())).thenReturn(Optional.of(role));
        when(userRepository.save(Mockito.any(User.class))).thenReturn(user);

        UserController.RoleAssignmentRequest req = new UserController.RoleAssignmentRequest();
        req.setRoleName("GRANTOR");

        mockMvc.perform(post("/api/users/1/roles")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Role assigned successfully"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.email").value("grantee@example.com"));
    }

    @Test
    @WithMockUser(roles = "GRANTOR")
    public void testAssignRoleForbiddenForGrantor() throws Exception {
        UserController.RoleAssignmentRequest req = new UserController.RoleAssignmentRequest();
        req.setRoleName("GRANTOR");

        mockMvc.perform(post("/api/users/1/roles")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testAssignRoleUnauthorized() throws Exception {
        UserController.RoleAssignmentRequest req = new UserController.RoleAssignmentRequest();
        req.setRoleName("GRANTOR");

        mockMvc.perform(post("/api/users/1/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }
}
