package com.portal.grant.repositories;

import com.portal.grant.models.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByGrantId(Long grantId);
}
