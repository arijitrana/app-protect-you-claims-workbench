package com.protectyou.claimsworkbench.respository;

import com.protectyou.claimsworkbench.entity.Claim;
import com.protectyou.claimsworkbench.enums.ClaimStatus;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long>, JpaSpecificationExecutor<Claim> {

    /** Worklist page: loads the to-one relations in the same query to avoid N+1 selects. */
    @Override
    @EntityGraph(attributePaths = {"policy", "claimant", "adjuster"})
    Page<Claim> findAll(Specification<Claim> spec, Pageable pageable);

    /** Claim detail: everything shown on the overview tab in one query. */
    @EntityGraph(attributePaths = {"policy.policyHolder", "claimant", "adjuster"})
    Optional<Claim> findWithDetailsById(Long id);

    /** Counts and outstanding liability (reserve minus paid), calculated in the database. */
    @Query("""
            SELECT c.currency AS currency,
                   COUNT(c) AS claimCount,
                   SUM(CASE WHEN c.dueDate < :today THEN 1 ELSE 0 END) AS overdueCount,
                   SUM(c.reserveAmount - c.paidAmount) AS outstandingAmount
            FROM Claim c
            LEFT JOIN c.adjuster a
            WHERE c.status IN :statuses
              AND (:allAdjusters = TRUE OR LOWER(a.email) = LOWER(:adjusterEmail))
            GROUP BY c.currency
            ORDER BY c.currency
            """)
    List<OutstandingByCurrency> summarizeByCurrency(@Param("statuses") Collection<ClaimStatus> statuses,
                                                    @Param("allAdjusters") boolean allAdjusters,
                                                    @Param("adjusterEmail") String adjusterEmail,
                                                    @Param("today") LocalDate today);

    default Claim getRequired(Long id) {
        return findById(id).orElseThrow(() -> new NotFoundException("Claim %d not found".formatted(id)));
    }
}
