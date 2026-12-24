package com.protectyou.claimsworkbench.respository;

import com.protectyou.claimsworkbench.entity.Document;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    @EntityGraph(attributePaths = "createdBy")
    List<Document> findByClaimIdOrderByCreatedOnDescIdDesc(Long claimId);

    boolean existsByIdAndClaimId(Long id, Long claimId);
}
