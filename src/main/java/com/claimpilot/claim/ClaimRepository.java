package com.claimpilot.claim;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;


public interface ClaimRepository extends JpaRepository<Claim, UUID> {
    @Query("Select c from Claim c join fetch c.policy")
    List<Claim> findAllWithPolicy();

}
