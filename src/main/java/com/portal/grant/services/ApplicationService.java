package com.portal.grant.services;

import com.portal.grant.models.Application;
import com.portal.grant.models.Grant;
import com.portal.grant.models.User;
import com.portal.grant.repositories.ApplicationRepository;
import com.portal.grant.repositories.GrantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private GrantRepository grantRepository;

    @Transactional
    public Application submitApplication(Long grantId, String proposal, User grantee) {
        Grant grant = grantRepository.findById(grantId)
                .orElseThrow(() -> new IllegalArgumentException("Grant not found"));

        Application application = new Application();
        application.setGrant(grant);
        application.setGrantee(grantee);
        application.setProposal(proposal);
        application.setStatus("submitted");

        return applicationRepository.save(application);
    }

    public List<Application> getApplicationsForGrant(Long grantId, User currentUser) {
        Grant grant = grantRepository.findById(grantId)
                .orElseThrow(() -> new IllegalArgumentException("Grant not found"));

        // Only the GRANTOR who owns the grant can view its applications
        if (!grant.getGrantor().getId().equals(currentUser.getId())) {
            throw new IllegalStateException("Only the grantor who owns the grant can view its applications");
        }

        return applicationRepository.findByGrantId(grantId);
    }

    public Application getApplicationById(Long appId, User currentUser) {
        Application application = applicationRepository.findById(appId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        // Access must be restricted to the GRANTEE who submitted it or the GRANTOR of the parent grant
        boolean isGrantee = application.getGrantee().getId().equals(currentUser.getId());
        boolean isGrantor = application.getGrant().getGrantor().getId().equals(currentUser.getId());

        if (!isGrantee && !isGrantor) {
            throw new IllegalStateException("Access denied to this application");
        }

        return application;
    }
}
