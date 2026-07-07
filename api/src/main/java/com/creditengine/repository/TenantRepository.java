package com.creditengine.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<TenantEntity, UUID> {}
