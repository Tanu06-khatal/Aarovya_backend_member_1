package com.aarovya.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aarovya.entity.ConsentEvent;

public interface ConsentEventRepository
        extends JpaRepository<ConsentEvent, Long> {

    List<ConsentEvent>
        findByConsentIdOrderByCreatedAtDescConsentEventIdDesc(
            Long consentId);
}