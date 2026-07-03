package com.portal.grant.models;

import javax.persistence.*;

@Entity
@Table(name = "applications")
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "grant_id", nullable = false)
    private Grant grant;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "grantee_id", nullable = false)
    private User grantee;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String proposal;

    @Column(nullable = false)
    private String status = "submitted"; // submitted, under_review, approved, rejected

    public Application() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Grant getGrant() {
        return grant;
    }

    public void setGrant(Grant grant) {
        this.grant = grant;
    }

    public User getGrantee() {
        return grantee;
    }

    public void setGrantee(User grantee) {
        this.grantee = grantee;
    }

    public String getProposal() {
        return proposal;
    }

    public void setProposal(String proposal) {
        this.proposal = proposal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
