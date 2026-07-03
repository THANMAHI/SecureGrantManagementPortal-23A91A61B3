package com.portal.grant.services;

import com.portal.grant.models.Application;
import com.portal.grant.models.Grant;
import com.portal.grant.models.User;
import com.portal.grant.repositories.ApplicationRepository;
import com.portal.grant.repositories.GrantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private GrantRepository grantRepository;

    @InjectMocks
    private ApplicationService applicationService;

    private User grantee;
    private User grantor;
    private User otherUser;
    private Grant grant;

    @BeforeEach
    public void setup() {
        grantee = new User();
        grantee.setId(20L);
        grantee.setName("Grantee");

        grantor = new User();
        grantor.setId(10L);
        grantor.setName("Grantor");

        otherUser = new User();
        otherUser.setId(30L);
        otherUser.setName("Other User");

        grant = new Grant();
        grant.setId(1L);
        grant.setGrantor(grantor);
    }

    @Test
    public void testSubmitApplicationSuccess() {
        when(grantRepository.findById(1L)).thenReturn(Optional.of(grant));
        
        Application app = new Application();
        when(applicationRepository.save(any(Application.class))).thenReturn(app);

        Application result = applicationService.submitApplication(1L, "Proposal text", grantee);
        assertSame(app, result);
    }

    @Test
    public void testSubmitApplicationGrantNotFound() {
        when(grantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            applicationService.submitApplication(1L, "Proposal text", grantee);
        });
    }

    @Test
    public void testGetApplicationsForGrantSuccess() {
        when(grantRepository.findById(1L)).thenReturn(Optional.of(grant));
        List<Application> apps = new ArrayList<>();
        when(applicationRepository.findByGrantId(1L)).thenReturn(apps);

        List<Application> result = applicationService.getApplicationsForGrant(1L, grantor);
        assertSame(apps, result);
    }

    @Test
    public void testGetApplicationsForGrantNotFound() {
        when(grantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            applicationService.getApplicationsForGrant(1L, grantor);
        });
    }

    @Test
    public void testGetApplicationsForGrantForbidden() {
        when(grantRepository.findById(1L)).thenReturn(Optional.of(grant));

        assertThrows(IllegalStateException.class, () -> {
            applicationService.getApplicationsForGrant(1L, otherUser);
        });
    }

    @Test
    public void testGetApplicationByIdSuccessAsGrantee() {
        Application app = new Application();
        app.setId(100L);
        app.setGrantee(grantee);
        app.setGrant(grant);

        when(applicationRepository.findById(100L)).thenReturn(Optional.of(app));

        Application result = applicationService.getApplicationById(100L, grantee);
        assertSame(app, result);
    }

    @Test
    public void testGetApplicationByIdSuccessAsGrantor() {
        Application app = new Application();
        app.setId(100L);
        app.setGrantee(grantee);
        app.setGrant(grant);

        when(applicationRepository.findById(100L)).thenReturn(Optional.of(app));

        Application result = applicationService.getApplicationById(100L, grantor);
        assertSame(app, result);
    }

    @Test
    public void testGetApplicationByIdNotFound() {
        when(applicationRepository.findById(100L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            applicationService.getApplicationById(100L, grantee);
        });
    }

    @Test
    public void testGetApplicationByIdForbidden() {
        Application app = new Application();
        app.setId(100L);
        app.setGrantee(grantee);
        app.setGrant(grant);

        when(applicationRepository.findById(100L)).thenReturn(Optional.of(app));

        assertThrows(IllegalStateException.class, () -> {
            applicationService.getApplicationById(100L, otherUser);
        });
    }
}
