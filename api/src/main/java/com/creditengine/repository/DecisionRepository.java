package com.creditengine.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DecisionRepository extends JpaRepository<DecisionEntity, UUID> {
}
