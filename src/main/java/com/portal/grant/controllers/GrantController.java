package com.portal.grant.controllers;

import com.portal.grant.models.Grant;
import com.portal.grant.models.User;
import com.portal.grant.services.GrantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grants")
public class GrantController {

    @Autowired
    private GrantService grantService;

    @GetMapping
    public ResponseEntity<List<Grant>> getAllGrants() {
        return ResponseEntity.ok(grantService.getAllGrants());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getGrantById(@PathVariable("id") Long id) {
        Grant grant = grantService.getGrantById(id)
                .orElseThrow(() -> new IllegalArgumentException("Grant not found"));
        return ResponseEntity.ok(grant);
    }

    @PostMapping
    @PreAuthorize("hasRole('GRANTOR')")
    public ResponseEntity<?> createGrant(@RequestBody GrantRequest request, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        Grant grant = grantService.createGrant(request.getTitle(), request.getDescription(), request.getAmount(), currentUser);
        return new ResponseEntity<>(grant, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('GRANTOR')")
    public ResponseEntity<?> updateGrant(@PathVariable("id") Long id, @RequestBody GrantRequest request, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Grant grant = grantService.updateGrant(id, request.getTitle(), request.getDescription(), request.getAmount(), currentUser);
            return ResponseEntity.ok(grant);
        } catch (IllegalStateException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('GRANTOR', 'ADMIN')")
    public ResponseEntity<?> deleteGrant(@PathVariable("id") Long id, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            grantService.deleteGrant(id, currentUser);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Grant deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
        }
    }

    public static class GrantRequest {
        private String title;
        private String description;
        private BigDecimal amount;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }
}
