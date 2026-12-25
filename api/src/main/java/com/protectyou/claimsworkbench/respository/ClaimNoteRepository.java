package com.protectyou.claimsworkbench.respository;

import com.protectyou.claimsworkbench.entity.ClaimNote;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClaimNoteRepository extends JpaRepository<ClaimNote, Long> {

    @EntityGraph(attributePaths = "createdBy")
    List<ClaimNote> findByClaimIdOrderByCreatedOnDescIdDesc(Long claimId);
}
