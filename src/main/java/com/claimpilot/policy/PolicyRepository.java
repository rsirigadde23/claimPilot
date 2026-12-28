package com.claimpilot.policy;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface PolicyRepository extends JpaRepository<Policy,UUID> {
    List<Policy> findByCustomerId(UUID customerId);

    @Query(value = "SELECT nextval('policy_number_seq')", nativeQuery = true)
    long nextPolicyNumber();}
