package com.protectyou.claimsworkbench.respository;

import com.protectyou.claimsworkbench.entity.ClaimEvent;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimEventRepository extends JpaRepository<ClaimEvent, Long> {

    @EntityGraph(attributePaths = "createdBy")
    List<ClaimEvent> findByClaimIdOrderByCreatedOnDescIdDesc(Long claimId);

}
