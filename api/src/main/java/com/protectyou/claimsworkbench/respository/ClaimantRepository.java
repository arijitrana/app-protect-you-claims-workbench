package com.protectyou.claimsworkbench.respository;

import com.protectyou.claimsworkbench.entity.Claimant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClaimantRepository extends JpaRepository<Claimant, Long> {
}
