package com.portal.grant.repositories;

import com.portal.grant.models.Grant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrantRepository extends JpaRepository<Grant, Long> {
}
