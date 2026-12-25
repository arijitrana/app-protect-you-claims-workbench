package com.protectyou.claimsworkbench.respository;

import com.protectyou.claimsworkbench.dto.ClaimFilterDto;
import com.protectyou.claimsworkbench.entity.Claim;
import com.protectyou.claimsworkbench.enums.ClaimPriority;
import com.protectyou.claimsworkbench.enums.ClaimStatus;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ClaimSpecification {
    private static final char ESCAPE = '\\';

    /**
     * Applies the filters and orders by urgency. A sort on the Pageable replaces the urgency order.
     *
     * @param adjusterEmail only claims assigned to this user, or null for everyone's
     */
    public static Specification<Claim> worklist(ClaimFilterDto filter, String adjusterEmail, LocalDate today) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (adjusterEmail != null) {
                predicates.add(cb.equal(cb.lower(root.get("adjuster").get("email")),
                        adjusterEmail.toLowerCase(Locale.ROOT)));
            }
            if (filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }
            if (StringUtils.hasText(filter.getMarket())) {
                predicates.add(cb.equal(root.get("policy").get("market"), filter.getMarket()));
            }
            if (filter.getPolicyType() != null) {
                predicates.add(cb.equal(root.get("policy").get("policyType"), filter.getPolicyType()));
            }
            if (StringUtils.hasText(filter.getSearch())) {
                predicates.add(matchesSearch(root, cb, filter.getSearch().trim()));
            }
            // The same specification also builds the count query, which must not be ordered.
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                query.orderBy(byUrgency(root, cb, today));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static Predicate matchesSearch(Root<Claim> root, CriteriaBuilder cb, String search) {
        String escaped = search.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        String pattern = "%" + escaped + "%";
        var claimantName = cb.concat(cb.concat(root.get("claimant").get("firstName"), " "),
                root.get("claimant").get("lastName"));
        return cb.or(
                cb.like(cb.lower(root.get("claimNumber")), pattern, ESCAPE),
                cb.like(cb.lower(claimantName), pattern, ESCAPE));
    }

    /** Open claims first, then overdue, then highest priority, then earliest due date. */
    private static List<Order> byUrgency(Root<Claim> root, CriteriaBuilder cb, LocalDate today) {
        return List.of(
                cb.asc(cb.<Integer>selectCase()
                        .when(root.get("status").in(ClaimStatus.OPEN), 0)
                        .otherwise(1)),
                cb.asc(cb.<Integer>selectCase()
                        .when(cb.lessThan(root.get("dueDate"), today), 0)
                        .otherwise(1)),
                cb.asc(cb.<Integer>selectCase()
                        .when(cb.equal(root.get("priority"), ClaimPriority.HIGH), 0)
                        .when(cb.equal(root.get("priority"), ClaimPriority.MEDIUM), 1)
                        .otherwise(2)),
                cb.asc(root.get("dueDate")),
                cb.asc(root.get("id")));
    }
}
