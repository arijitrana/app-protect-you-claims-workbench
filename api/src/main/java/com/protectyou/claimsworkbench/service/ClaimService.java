package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.dto.ClaimDetailDto;
import com.protectyou.claimsworkbench.dto.ClaimDetailDto.ClaimantDto;
import com.protectyou.claimsworkbench.dto.ClaimDetailDto.PolicyDto;
import com.protectyou.claimsworkbench.dto.ClaimEventDto;
import com.protectyou.claimsworkbench.dto.ClaimFilterDto;
import com.protectyou.claimsworkbench.dto.ClaimListItemDto;
import com.protectyou.claimsworkbench.dto.PageDto;
import com.protectyou.claimsworkbench.dto.WorkloadSummaryDto;
import com.protectyou.claimsworkbench.dto.WorkloadSummaryDto.OutstandingDto;
import com.protectyou.claimsworkbench.entity.Claim;
import com.protectyou.claimsworkbench.entity.Claimant;
import com.protectyou.claimsworkbench.entity.Policy;
import com.protectyou.claimsworkbench.entity.PolicyHolder;
import com.protectyou.claimsworkbench.entity.User;
import com.protectyou.claimsworkbench.enums.ClaimStatus;
import com.protectyou.claimsworkbench.exception.CustomException;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.respository.ClaimEventRepository;
import com.protectyou.claimsworkbench.respository.ClaimRepository;
import com.protectyou.claimsworkbench.respository.ClaimSpecification;
import com.protectyou.claimsworkbench.respository.OutstandingByCurrency;
import com.protectyou.claimsworkbench.util.UserInfoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ClaimService {
    private static final Set<String> SORT_FIELDS = Set.of(
            "claimNumber",
            "dueDate",
            "reportedDate",
            "status"
    );

    private final ClaimRepository claimRepository;
    private final ClaimEventRepository claimEventRepository;
    private final UserInfoUtil userInfoUtil;

    public PageDto<ClaimListItemDto> searchClaims(ClaimFilterDto filter, Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORT_FIELDS.contains(order.getProperty())) {
                throw new CustomException("Cannot sort by '%s'".formatted(order.getProperty()));
            }
        }
        String adjusterEmail = Boolean.FALSE.equals(filter.getMine()) ? null : userInfoUtil.getUserEmail();
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        Page<Claim> claims = claimRepository.findAll(
                ClaimSpecification.worklist(filter, adjusterEmail, today), withTieBreaker(pageable));
        return PageDto.<ClaimListItemDto>builder()
                .content(claims.stream().map(claim -> toListItem(claim, today)).toList())
                .page(claims.getNumber())
                .size(claims.getSize())
                .totalElements(claims.getTotalElements())
                .totalPages(claims.getTotalPages())
                .build();
    }

    public ClaimDetailDto getClaim(long id) {
        return claimRepository.findWithDetailsById(id)
                .map(this::toDetail)
                .orElseThrow(() -> claimNotFound(id));
    }

    /**
     * What happened to a claim, newest first
     */
    public List<ClaimEventDto> getClaimEvents(long id) {
        if (!claimRepository.existsById(id)) {
            throw claimNotFound(id);
        }
        return claimEventRepository.findByClaimIdOrderByCreatedOnDescIdDesc(id).stream()
                .map(event -> ClaimEventDto.builder()
                        .id(event.getId())
                        .eventType(event.getEventType())
                        .oldValue(event.getOldValue())
                        .newValue(event.getNewValue())
                        .reason(event.getReason())
                        .createdByName(fullName(event.getCreatedBy()))
                        .createdOn(event.getCreatedOn())
                        .build())
                .toList();
    }

    /**
     * @param mine when true, only claims assigned to the logged-in user
     */
    public WorkloadSummaryDto getWorkloadSummary(boolean mine) {
        List<OutstandingByCurrency> rows =
                claimRepository.summarizeByCurrency(
                        ClaimStatus.OPEN,
                        !mine,
                        userInfoUtil.getUserEmail(),
                        LocalDate.now(ZoneId.systemDefault())
                );
        return WorkloadSummaryDto.builder()
                .openClaims(rows.stream().mapToLong(OutstandingByCurrency::getClaimCount).sum())
                .overdueClaims(rows.stream().mapToLong(OutstandingByCurrency::getOverdueCount).sum())
                .outstanding(rows.stream()
                        .map(row -> new OutstandingDto(row.getCurrency(), row.getOutstandingAmount()))
                        .toList())
                .build();
    }

    /**
     * Many claims share a status or due date.
     * Without a unique last sort, they could repeat or go missing between pages.
     */
    private Pageable withTieBreaker(Pageable pageable) {
        if (pageable.getSort().isUnsorted()) {
            return pageable;
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort().and(Sort.by("id")));
    }

    private ClaimListItemDto toListItem(Claim claim, LocalDate today) {
        return ClaimListItemDto.builder()
                .id(claim.getId())
                .claimNumber(claim.getClaimNumber())
                .claimantName(claim.getClaimant().getFirstName() + " " + claim.getClaimant().getLastName())
                .policyType(claim.getPolicy().getPolicyType())
                .market(claim.getPolicy().getMarket())
                .status(claim.getStatus())
                .priority(claim.getPriority())
                .dueDate(claim.getDueDate())
                .overdue(isOverdue(claim, today))
                .currency(claim.getCurrency())
                .outstandingAmount(claim.getReserveAmount().subtract(claim.getPaidAmount()))
                .adjusterName(fullName(claim.getAdjuster()))
                .build();
    }

    private ClaimDetailDto toDetail(Claim claim) {
        Claimant claimant = claim.getClaimant();
        Policy policy = claim.getPolicy();
        PolicyHolder holder = policy.getPolicyHolder();
        return ClaimDetailDto.builder()
                .id(claim.getId())
                .claimNumber(claim.getClaimNumber())
                .status(claim.getStatus())
                .priority(claim.getPriority())
                .incidentDate(claim.getIncidentDate())
                .reportedDate(claim.getReportedDate())
                .dueDate(claim.getDueDate())
                .overdue(isOverdue(claim, LocalDate.now(ZoneId.systemDefault())))
                .incidentLocation(claim.getIncidentLocation())
                .description(claim.getDescription())
                .currency(claim.getCurrency())
                .reserveAmount(claim.getReserveAmount())
                .paidAmount(claim.getPaidAmount())
                .outstandingAmount(claim.getReserveAmount().subtract(claim.getPaidAmount()))
                .adjusterName(fullName(claim.getAdjuster()))
                .claimant(ClaimantDto.builder()
                        .name(claimant.getFirstName() + " " + claimant.getLastName())
                        .email(claimant.getEmail())
                        .phone(claimant.getPhone())
                        .policyHolder(claimant.getPolicyHolder() != null)
                        .build())
                .policy(PolicyDto.builder()
                        .policyNumber(policy.getPolicyNumber())
                        .policyType(policy.getPolicyType())
                        .market(policy.getMarket())
                        .currency(policy.getCurrency())
                        .coverageLimit(policy.getCoverageLimit())
                        .startDate(policy.getStartDate())
                        .endDate(policy.getEndDate())
                        .holderName(holder.getFirstName() + " " + holder.getLastName())
                        .holderEmail(holder.getEmail())
                        .holderPhone(holder.getPhone())
                        .build())
                .updatedOn(claim.getUpdatedOn())
                .version(claim.getVersion())
                .build();
    }

    private boolean isOverdue(Claim claim, LocalDate today) {
        return claim.getStatus().isOpen() && claim.getDueDate().isBefore(today);
    }

    private String fullName(User user) {
        return user == null ? null : user.getFirstName() + " " + user.getLastName();
    }

    private NotFoundException claimNotFound(long id) {
        return new NotFoundException("Claim %d not found".formatted(id));
    }
}
