package com.portal.grant.services;

import com.portal.grant.models.Grant;
import com.portal.grant.models.User;
import com.portal.grant.repositories.GrantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class GrantService {

    @Autowired
    private GrantRepository grantRepository;

    public List<Grant> getAllGrants() {
        return grantRepository.findAll();
    }

    public Optional<Grant> getGrantById(Long id) {
        return grantRepository.findById(id);
    }

    @Transactional
    public Grant createGrant(String title, String description, BigDecimal amount, User grantor) {
        Grant grant = new Grant();
        grant.setTitle(title);
        grant.setDescription(description);
        grant.setAmount(amount);
        grant.setGrantor(grantor);
        return grantRepository.save(grant);
    }

    @Transactional
    public Grant updateGrant(Long id, String title, String description, BigDecimal amount, User currentUser) {
        Grant grant = grantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Grant not found"));

        // Only the GRANTOR who owns the grant can update it
        if (!grant.getGrantor().getId().equals(currentUser.getId())) {
            throw new IllegalStateException("Only the owner of the grant can update it");
        }

        grant.setTitle(title);
        grant.setDescription(description);
        grant.setAmount(amount);
        return grantRepository.save(grant);
    }

    @Transactional
    public void deleteGrant(Long id, User currentUser) {
        Grant grant = grantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Grant not found"));

        // Only the owner or an ADMIN can delete the grant
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ADMIN"));
        boolean isOwner = grant.getGrantor().getId().equals(currentUser.getId());

        if (!isOwner && !isAdmin) {
            throw new IllegalStateException("Only the owner of the grant or an Admin can delete it");
        }

        grantRepository.delete(grant);
    }
}
