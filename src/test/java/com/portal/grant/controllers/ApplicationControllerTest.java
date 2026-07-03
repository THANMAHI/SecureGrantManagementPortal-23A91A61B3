package com.portal.grant.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portal.grant.config.SecurityConfig;
import com.portal.grant.models.Application;
import com.portal.grant.models.Grant;
import com.portal.grant.models.Role;
import com.portal.grant.models.User;
import com.portal.grant.repositories.UserRepository;
import com.portal.grant.security.JwtAuthenticationFilter;
import com.portal.grant.security.JwtTokenProvider;
import com.portal.grant.services.ApplicationService;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ApplicationController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
public class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplicationService applicationService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private ObjectMapper objectMapper;

    private User grantorUser;
    private User granteeUser;
    private User otherUser;
    private UsernamePasswordAuthenticationToken grantorAuth;
    private UsernamePasswordAuthenticationToken granteeAuth;
    private UsernamePasswordAuthenticationToken otherAuth;

    @BeforeEach
    public void setup() throws Exception {
        // Mock Grantor
        grantorUser = new User();
        grantorUser.setId(10L);
        grantorUser.setName("Grantor User");
        grantorUser.setEmail("grantor@example.com");
        Role grantorRole = new Role("GRANTOR");
        grantorUser.getRoles().add(grantorRole);
        grantorAuth = new UsernamePasswordAuthenticationToken(
                grantorUser, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_GRANTOR")));

        // Mock Grantee
        granteeUser = new User();
        granteeUser.setId(20L);
        granteeUser.setName("Grantee User");
        granteeUser.setEmail("grantee@example.com");
        Role granteeRole = new Role("GRANTEE");
        granteeUser.getRoles().add(granteeRole);
        granteeAuth = new UsernamePasswordAuthenticationToken(
                granteeUser, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_GRANTEE")));

        // Mock Other User
        otherUser = new User();
        otherUser.setId(30L);
        otherUser.setName("Other User");
        otherUser.setEmail("other@example.com");
        Role otherRole = new Role("GRANTEE");
        otherUser.getRoles().add(otherRole);
        otherAuth = new UsernamePasswordAuthenticationToken(
                otherUser, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_GRANTEE")));
    }

    @Test
    public void testApplyForGrantSuccess() throws Exception {
        Grant grant = new Grant();
        grant.setId(1L);

        Application app = new Application();
        app.setId(100L);
        app.setGrant(grant);
        app.setGrantee(granteeUser);
        app.setProposal("This is my proposal content.");
        app.setStatus("submitted");

        when(applicationService.submitApplication(anyLong(), any(), any())).thenReturn(app);

        ApplicationController.ApplicationRequest req = new ApplicationController.ApplicationRequest();
        req.setProposal("This is my proposal content.");

        mockMvc.perform(post("/api/grants/1/apply")
                        .with(authentication(granteeAuth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.proposal").value("This is my proposal content."))
                .andExpect(jsonPath("$.status").value("submitted"));
    }

    @Test
    public void testApplyForGrantForbiddenForGrantor() throws Exception {
        ApplicationController.ApplicationRequest req = new ApplicationController.ApplicationRequest();
        req.setProposal("Proposal content");

        mockMvc.perform(post("/api/grants/1/apply")
                        .with(authentication(grantorAuth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetApplicationsForGrantSuccess() throws Exception {
        List<Application> apps = new ArrayList<>();
        Application app = new Application();
        app.setId(100L);
        app.setProposal("Proposal");
        apps.add(app);

        when(applicationService.getApplicationsForGrant(anyLong(), any())).thenReturn(apps);

        mockMvc.perform(get("/api/grants/1/applications")
                        .with(authentication(grantorAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100));
    }

    @Test
    public void testGetApplicationsForGrantForbiddenForNonOwner() throws Exception {
        when(applicationService.getApplicationsForGrant(anyLong(), any()))
                .thenThrow(new IllegalStateException("Only the grantor who owns the grant can view its applications"));

        mockMvc.perform(get("/api/grants/1/applications")
                        .with(authentication(grantorAuth)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Only the grantor who owns the grant can view its applications"));
    }

    @Test
    public void testGetApplicationByIdSuccess() throws Exception {
        Application app = new Application();
        app.setId(100L);
        app.setProposal("Proposal");

        when(applicationService.getApplicationById(anyLong(), any())).thenReturn(app);

        mockMvc.perform(get("/api/applications/100")
                        .with(authentication(granteeAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100));
    }

    @Test
    public void testGetApplicationByIdForbiddenForOther() throws Exception {
        when(applicationService.getApplicationById(anyLong(), any()))
                .thenThrow(new IllegalStateException("Access denied to this application"));

        mockMvc.perform(get("/api/applications/100")
                        .with(authentication(otherAuth)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Access denied to this application"));
    }
}
