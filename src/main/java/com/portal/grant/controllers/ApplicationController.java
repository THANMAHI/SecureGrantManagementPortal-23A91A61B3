package com.portal.grant.controllers;

import com.portal.grant.models.Application;
import com.portal.grant.models.User;
import com.portal.grant.services.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @PostMapping("/api/grants/{grantId}/apply")
    @PreAuthorize("hasRole('GRANTEE')")
    public ResponseEntity<?> applyForGrant(@PathVariable("grantId") Long grantId, @RequestBody ApplicationRequest request, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        Application application = applicationService.submitApplication(grantId, request.getProposal(), currentUser);
        return new ResponseEntity<>(application, HttpStatus.CREATED);
    }

    @GetMapping("/api/grants/{grantId}/applications")
    @PreAuthorize("hasRole('GRANTOR')")
    public ResponseEntity<?> getApplicationsForGrant(@PathVariable("grantId") Long grantId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            List<Application> applications = applicationService.getApplicationsForGrant(grantId, currentUser);
            return ResponseEntity.ok(applications);
        } catch (IllegalStateException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping("/api/applications/{appId}")
    public ResponseEntity<?> getApplicationById(@PathVariable("appId") Long appId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Application application = applicationService.getApplicationById(appId, currentUser);
            return ResponseEntity.ok(application);
        } catch (IllegalStateException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
        }
    }

    public static class ApplicationRequest {
        private String proposal;

        public String getProposal() {
            return proposal;
        }

        public void setProposal(String proposal) {
            this.proposal = proposal;
        }
    }
}
