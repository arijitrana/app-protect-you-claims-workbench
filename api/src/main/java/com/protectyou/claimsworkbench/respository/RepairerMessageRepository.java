package com.protectyou.claimsworkbench.respository;

import com.protectyou.claimsworkbench.entity.RepairerMessage;
import com.protectyou.claimsworkbench.enums.MessageStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepairerMessageRepository extends JpaRepository<RepairerMessage, Long> {

    @EntityGraph(attributePaths = {"repairer", "createdBy"})
    List<RepairerMessage> findByClaimIdOrderByCreatedOnDescIdDesc(Long claimId);

    @EntityGraph(attributePaths = {"repairer", "createdBy"})
    Optional<RepairerMessage> findByIdAndClaimId(Long id, Long claimId);

    /** The next messages to send, oldest first. */
    @EntityGraph(attributePaths = "repairer")
    List<RepairerMessage> findTop20ByStatusOrderById(MessageStatus status);
}
