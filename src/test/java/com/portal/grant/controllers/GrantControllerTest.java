package com.portal.grant.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portal.grant.config.SecurityConfig;
import com.portal.grant.models.Grant;
import com.portal.grant.models.Role;
import com.portal.grant.models.User;
import com.portal.grant.repositories.UserRepository;
import com.portal.grant.security.JwtAuthenticationFilter;
import com.portal.grant.security.JwtTokenProvider;
import com.portal.grant.services.GrantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GrantController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
public class GrantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GrantService grantService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private ObjectMapper objectMapper;

    private User grantorUser;
    private User granteeUser;
    private User adminUser;
    private UsernamePasswordAuthenticationToken grantorAuth;
    private UsernamePasswordAuthenticationToken granteeAuth;
    private UsernamePasswordAuthenticationToken adminAuth;

    @BeforeEach
    public void setup() throws Exception {
        // Mock Grantor User
        grantorUser = new User();
        grantorUser.setId(10L);
        grantorUser.setName("Grantor User");
        grantorUser.setEmail("grantor@example.com");
        Role grantorRole = new Role("GRANTOR");
        grantorUser.getRoles().add(grantorRole);
        grantorAuth = new UsernamePasswordAuthenticationToken(
                grantorUser, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_GRANTOR")));

        // Mock Grantee User
        granteeUser = new User();
        granteeUser.setId(20L);
        granteeUser.setName("Grantee User");
        granteeUser.setEmail("grantee@example.com");
        Role granteeRole = new Role("GRANTEE");
        granteeUser.getRoles().add(granteeRole);
        granteeAuth = new UsernamePasswordAuthenticationToken(
                granteeUser, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_GRANTEE")));

        // Mock Admin User
        adminUser = new User();
        adminUser.setId(30L);
        adminUser.setName("Admin User");
        adminUser.setEmail("admin@example.com");
        Role adminRole = new Role("ADMIN");
        adminUser.getRoles().add(adminRole);
        adminAuth = new UsernamePasswordAuthenticationToken(
                adminUser, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    @Test
    public void testCreateGrantSuccess() throws Exception {
        Grant grant = new Grant();
        grant.setId(1L);
        grant.setTitle("Research Funding");
        grant.setDescription("Funding for research project");
        grant.setAmount(new BigDecimal("50000.00"));
        grant.setGrantor(grantorUser);

        when(grantService.createGrant(any(), any(), any(), any())).thenReturn(grant);

        GrantController.GrantRequest req = new GrantController.GrantRequest();
        req.setTitle("Research Funding");
        req.setDescription("Funding for research project");
        req.setAmount(new BigDecimal("50000.00"));

        mockMvc.perform(post("/api/grants")
                        .with(authentication(grantorAuth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Research Funding"))
                .andExpect(jsonPath("$.amount").value(50000.00));
    }

    @Test
    public void testCreateGrantForbiddenForGrantee() throws Exception {
        GrantController.GrantRequest req = new GrantController.GrantRequest();
        req.setTitle("Research Funding");
        req.setDescription("Funding for research project");
        req.setAmount(new BigDecimal("50000.00"));

        mockMvc.perform(post("/api/grants")
                        .with(authentication(granteeAuth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetAllGrants() throws Exception {
        List<Grant> grants = new ArrayList<>();
        Grant grant = new Grant();
        grant.setId(1L);
        grant.setTitle("Research Funding");
        grant.setAmount(new BigDecimal("50000.00"));
        grants.add(grant);

        when(grantService.getAllGrants()).thenReturn(grants);

        mockMvc.perform(get("/api/grants")
                        .with(authentication(granteeAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Research Funding"));
    }

    @Test
    public void testUpdateGrantSuccess() throws Exception {
        Grant grant = new Grant();
        grant.setId(1L);
        grant.setTitle("Updated Title");
        grant.setAmount(new BigDecimal("60000.00"));
        grant.setGrantor(grantorUser);

        when(grantService.updateGrant(anyLong(), any(), any(), any(), any())).thenReturn(grant);

        GrantController.GrantRequest req = new GrantController.GrantRequest();
        req.setTitle("Updated Title");
        req.setDescription("Updated description");
        req.setAmount(new BigDecimal("60000.00"));

        mockMvc.perform(put("/api/grants/1")
                        .with(authentication(grantorAuth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.amount").value(60000.00));
    }

    @Test
    public void testUpdateGrantForbiddenForNonOwner() throws Exception {
        when(grantService.updateGrant(anyLong(), any(), any(), any(), any()))
                .thenThrow(new IllegalStateException("Only the owner of the grant can update it"));

        GrantController.GrantRequest req = new GrantController.GrantRequest();
        req.setTitle("Updated Title");
        req.setAmount(new BigDecimal("60000.00"));

        mockMvc.perform(put("/api/grants/1")
                        .with(authentication(grantorAuth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Only the owner of the grant can update it"));
    }

    @Test
    public void testDeleteGrantSuccessForOwner() throws Exception {
        doNothing().when(grantService).deleteGrant(anyLong(), any());

        mockMvc.perform(delete("/api/grants/1")
                        .with(authentication(grantorAuth))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Grant deleted successfully"));
    }

    @Test
    public void testDeleteGrantSuccessForAdmin() throws Exception {
        doNothing().when(grantService).deleteGrant(anyLong(), any());

        mockMvc.perform(delete("/api/grants/1")
                        .with(authentication(adminAuth))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Grant deleted successfully"));
    }
}
