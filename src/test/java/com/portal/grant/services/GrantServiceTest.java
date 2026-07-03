package com.portal.grant.services;

import com.portal.grant.models.Grant;
import com.portal.grant.models.Role;
import com.portal.grant.models.User;
import com.portal.grant.repositories.GrantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GrantServiceTest {

    @Mock
    private GrantRepository grantRepository;

    @InjectMocks
    private GrantService grantService;

    private User grantor;
    private User otherUser;
    private User admin;

    @BeforeEach
    public void setup() {
        grantor = new User();
        grantor.setId(10L);
        grantor.setName("Grantor");
        Role grantorRole = new Role("GRANTOR");
        grantor.getRoles().add(grantorRole);

        otherUser = new User();
        otherUser.setId(20L);
        otherUser.setName("Other User");
        Role granteeRole = new Role("GRANTEE");
        otherUser.getRoles().add(granteeRole);

        admin = new User();
        admin.setId(30L);
        admin.setName("Admin");
        Role adminRole = new Role("ADMIN");
        admin.getRoles().add(adminRole);
    }

    @Test
    public void testGetAllGrants() {
        List<Grant> grants = new ArrayList<>();
        when(grantRepository.findAll()).thenReturn(grants);

        List<Grant> result = grantService.getAllGrants();
        assertSame(grants, result);
    }

    @Test
    public void testGetGrantById() {
        Grant grant = new Grant();
        when(grantRepository.findById(1L)).thenReturn(Optional.of(grant));

        Optional<Grant> result = grantService.getGrantById(1L);
        assertTrue(result.isPresent());
        assertSame(grant, result.get());
    }

    @Test
    public void testCreateGrant() {
        Grant grant = new Grant();
        when(grantRepository.save(any(Grant.class))).thenReturn(grant);

        Grant result = grantService.createGrant("Title", "Desc", new BigDecimal("1000.00"), grantor);
        assertSame(grant, result);
    }

    @Test
    public void testUpdateGrantSuccess() {
        Grant grant = new Grant();
        grant.setId(1L);
        grant.setGrantor(grantor);

        when(grantRepository.findById(1L)).thenReturn(Optional.of(grant));
        when(grantRepository.save(any(Grant.class))).thenReturn(grant);

        Grant result = grantService.updateGrant(1L, "New Title", "New Desc", new BigDecimal("2000.00"), grantor);
        assertNotNull(result);
        assertEquals("New Title", grant.getTitle());
    }

    @Test
    public void testUpdateGrantNotFound() {
        when(grantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            grantService.updateGrant(1L, "Title", "Desc", BigDecimal.ZERO, grantor);
        });
    }

    @Test
    public void testUpdateGrantForbidden() {
        Grant grant = new Grant();
        grant.setId(1L);
        grant.setGrantor(grantor);

        when(grantRepository.findById(1L)).thenReturn(Optional.of(grant));

        assertThrows(IllegalStateException.class, () -> {
            grantService.updateGrant(1L, "Title", "Desc", BigDecimal.ZERO, otherUser);
        });
    }

    @Test
    public void testDeleteGrantSuccessAsOwner() {
        Grant grant = new Grant();
        grant.setId(1L);
        grant.setGrantor(grantor);

        when(grantRepository.findById(1L)).thenReturn(Optional.of(grant));
        doNothing().when(grantRepository).delete(grant);

        grantService.deleteGrant(1L, grantor);
        verify(grantRepository).delete(grant);
    }

    @Test
    public void testDeleteGrantSuccessAsAdmin() {
        Grant grant = new Grant();
        grant.setId(1L);
        grant.setGrantor(grantor);

        when(grantRepository.findById(1L)).thenReturn(Optional.of(grant));
        doNothing().when(grantRepository).delete(grant);

        grantService.deleteGrant(1L, admin);
        verify(grantRepository).delete(grant);
    }

    @Test
    public void testDeleteGrantNotFound() {
        when(grantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            grantService.deleteGrant(1L, grantor);
        });
    }

    @Test
    public void testDeleteGrantForbidden() {
        Grant grant = new Grant();
        grant.setId(1L);
        grant.setGrantor(grantor);

        when(grantRepository.findById(1L)).thenReturn(Optional.of(grant));

        assertThrows(IllegalStateException.class, () -> {
            grantService.deleteGrant(1L, otherUser);
        });
    }
}
