package com.protectyou.claimsworkbench.entity;

import com.protectyou.claimsworkbench.enums.ClaimPriority;
import com.protectyou.claimsworkbench.enums.ClaimStatus;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "claim")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class Claim extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "claim_id")
    private Long id;

    @Column(name = "claim_number", nullable = false, length = 30, unique = true)
    private String claimNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false, foreignKey = @ForeignKey(name = "fk_claim_policy_id"))
    private Policy policy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claimant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_claim_claimant_id"))
    private Claimant claimant;

    /** Null until the claim is assigned. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adjuster_id", foreignKey = @ForeignKey(name = "fk_claim_adjuster_id"))
    private User adjuster;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ClaimStatus status = ClaimStatus.NEW;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 10)
    private ClaimPriority priority = ClaimPriority.MEDIUM;

    @Column(name = "incident_date", nullable = false)
    private LocalDate incidentDate;

    @Column(name = "reported_date", nullable = false)
    private LocalDate reportedDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "incident_location", length = 255)
    private String incidentLocation;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Builder.Default
    @Column(name = "reserve_amount", nullable = false, precision = 15, scale = 2,
            check = @CheckConstraint(constraint = "reserve_amount >= 0"))
    private BigDecimal reserveAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "paid_amount", nullable = false, precision = 15, scale = 2,
            check = @CheckConstraint(constraint = "paid_amount >= 0"))
    private BigDecimal paidAmount = BigDecimal.ZERO;

    /** Managed by JPA. Leave null on new claims, or Spring Data treats them as existing rows. */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
