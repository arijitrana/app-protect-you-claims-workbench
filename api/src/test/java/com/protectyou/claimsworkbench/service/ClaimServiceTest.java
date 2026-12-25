package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.config.JpaAuditingConfig;
import com.protectyou.claimsworkbench.dto.ClaimDetailDto;
import com.protectyou.claimsworkbench.dto.ClaimEventDto;
import com.protectyou.claimsworkbench.dto.ClaimFilterDto;
import com.protectyou.claimsworkbench.dto.ClaimListItemDto;
import com.protectyou.claimsworkbench.dto.WorkloadSummaryDto;
import com.protectyou.claimsworkbench.dto.WorkloadSummaryDto.OutstandingDto;
import com.protectyou.claimsworkbench.entity.Claim;
import com.protectyou.claimsworkbench.entity.ClaimEvent;
import com.protectyou.claimsworkbench.entity.Claimant;
import com.protectyou.claimsworkbench.entity.Policy;
import com.protectyou.claimsworkbench.entity.PolicyHolder;
import com.protectyou.claimsworkbench.entity.User;
import com.protectyou.claimsworkbench.enums.ClaimEventType;
import com.protectyou.claimsworkbench.enums.ClaimPriority;
import com.protectyou.claimsworkbench.enums.ClaimStatus;
import com.protectyou.claimsworkbench.enums.PolicyType;
import com.protectyou.claimsworkbench.enums.UserRole;
import com.protectyou.claimsworkbench.exception.CustomException;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.util.UserInfoUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.protectyou.claimsworkbench.enums.ClaimPriority.HIGH;
import static com.protectyou.claimsworkbench.enums.ClaimPriority.LOW;
import static com.protectyou.claimsworkbench.enums.ClaimStatus.APPROVED;
import static com.protectyou.claimsworkbench.enums.ClaimStatus.CLOSED;
import static com.protectyou.claimsworkbench.enums.ClaimStatus.NEW;
import static com.protectyou.claimsworkbench.enums.ClaimStatus.UNDER_REVIEW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import({JpaAuditingConfig.class, ClaimService.class, UserInfoUtil.class})
@WithMockUser("Mei@example.com")
class ClaimServiceTest {
    private static final PageRequest FIRST_PAGE = PageRequest.of(0, 10);

    @Autowired
    private ClaimService claimService;
    @Autowired
    private TestEntityManager em;

    private User mei;
    private User arun;

    @BeforeEach
    void setUp() {
        mei = user("mei@example.com", "Mei");
        arun = user("arun@example.com", "Arun");
        Policy sg = policy("P-SG", PolicyType.MOTOR, "SG", "SGD");
        Policy th = policy("P-TH", PolicyType.PROPERTY, "TH", "THB");

        claim("CLOSED-OLD", sg, "Ben", "Lee", mei, CLOSED, HIGH, -30, "900", "900");
        claim("HIGH-LATER", sg, "Ben", "Lee", mei, NEW, HIGH, 5, "1000", "0");
        claim("LOW-OVERDUE", sg, "Raj", "Pillai", mei, UNDER_REVIEW, LOW, -1, "8000", "3000");
        claim("HIGH-OVERDUE", th, "Nok", "S_uksai", mei, APPROVED, HIGH, -1, "70000", "20000");
        claim("LOW-SOON", sg, "Raj", "Pillai", mei, NEW, LOW, 1, "500", "0");
        claim("ARUN-1", sg, "Ben", "Lee", arun, NEW, HIGH, -2, "100", "0");
        claim("UNASSIGNED", th, "Nok", "Suksai", null, NEW, LOW, 3, "10", "0");
        em.flush();
        em.clear();
    }

    @Test
    void myClaimsAreOrderedByUrgency() {
        assertThat(numbers(new ClaimFilterDto(), true))
                .containsExactly("HIGH-OVERDUE", "LOW-OVERDUE", "HIGH-LATER", "LOW-SOON", "CLOSED-OLD");
    }

    @Test
    void allClaimsIncludeOtherAdjustersAndUnassigned() {
        assertThat(numbers(new ClaimFilterDto(), false)).hasSize(7).contains("ARUN-1", "UNASSIGNED");
    }

    @Test
    void filtersCombine() {
        assertThat(numbers(ClaimFilterDto.builder().status(NEW).market("SG").policyType(PolicyType.MOTOR).build(), true))
                .containsExactly("HIGH-LATER", "LOW-SOON");
    }

    @Test
    void searchMatchesClaimNumberOrFullNameAndIgnoresCase() {
        assertThat(numbers(ClaimFilterDto.builder().search("raj pil").build(), true))
                .containsExactly("LOW-OVERDUE", "LOW-SOON");
        assertThat(numbers(ClaimFilterDto.builder().search("arun-1").build(), false)).containsExactly("ARUN-1");
    }

    @Test
    void searchTreatsWildcardsAsText() {
        assertThat(numbers(ClaimFilterDto.builder().search("%").build(), false)).isEmpty();
        assertThat(numbers(ClaimFilterDto.builder().search("s_u").build(), false)).containsExactly("HIGH-OVERDUE");
    }

    @Test
    void closedClaimsAreNotOverdue() {
        List<ClaimListItemDto> items = claimService.searchClaims(new ClaimFilterDto(), FIRST_PAGE).getContent();
        assertThat(items).filteredOn(ClaimListItemDto::isOverdue)
                .extracting(ClaimListItemDto::getClaimNumber)
                .containsExactly("HIGH-OVERDUE", "LOW-OVERDUE");
    }

    @Test
    void pagingReportsTotals() {
        var page = claimService.searchClaims(new ClaimFilterDto(), PageRequest.of(1, 2));
        assertThat(page.getContent()).extracting(ClaimListItemDto::getClaimNumber)
                .containsExactly("HIGH-LATER", "LOW-SOON");
        assertThat(page.getTotalElements()).isEqualTo(5);
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void requestedSortReplacesUrgencyAndUnknownFieldsAreRejected() {
        var byNumber = PageRequest.of(0, 10, Sort.by("claimNumber"));
        assertThat(claimService.searchClaims(new ClaimFilterDto(), byNumber).getContent())
                .extracting(ClaimListItemDto::getClaimNumber)
                .containsExactly("CLOSED-OLD", "HIGH-LATER", "HIGH-OVERDUE", "LOW-OVERDUE", "LOW-SOON");
        var byPassword = PageRequest.of(0, 10, Sort.by("adjuster.password"));
        assertThatThrownBy(() -> claimService.searchClaims(new ClaimFilterDto(), byPassword))
                .isInstanceOf(CustomException.class);
    }

    @Test
    void sortingByATiedFieldKeepsPagesStable() {
        List<String> paged = new ArrayList<>();
        for (int page = 0; page < 4; page++) {
            var request = PageRequest.of(page, 1, Sort.by(Sort.Direction.DESC, "status"));
            ClaimFilterDto filter = ClaimFilterDto.builder().mine(false).status(NEW).build();
            claimService.searchClaims(filter, request).getContent().forEach(item -> paged.add(item.getClaimNumber()));
        }
        assertThat(paged).containsExactly("HIGH-LATER", "LOW-SOON", "ARUN-1", "UNASSIGNED");
    }

    @Test
    void summaryCountsOpenClaimsAndKeepsCurrenciesSeparate() {
        WorkloadSummaryDto mine = claimService.getWorkloadSummary(true);
        assertThat(mine.getOpenClaims()).isEqualTo(4);
        assertThat(mine.getOverdueClaims()).isEqualTo(2);
        assertThat(mine.getOutstanding()).containsExactly(
                new OutstandingDto("SGD", new BigDecimal("6500.00")),
                new OutstandingDto("THB", new BigDecimal("50000.00")));

        WorkloadSummaryDto all = claimService.getWorkloadSummary(false);
        assertThat(all.getOpenClaims()).isEqualTo(6);
        assertThat(all.getOverdueClaims()).isEqualTo(3);
    }

    @Test
    @WithMockUser("nobody@example.com")
    void summaryIsEmptyWithoutClaims() {
        assertThat(claimService.getWorkloadSummary(true))
                .isEqualTo(new WorkloadSummaryDto(0, 0, List.of()));
    }

    @Test
    void claimDetailIncludesRelatedRecords() {
        ClaimDetailDto claim = claimService.getClaim(find("LOW-OVERDUE").getId());
        assertThat(claim.getOutstandingAmount()).isEqualByComparingTo("5000");
        assertThat(claim.isOverdue()).isTrue();
        assertThat(claim.getAdjusterName()).isEqualTo("Mei Test");
        assertThat(claim.getClaimant().getName()).isEqualTo("Raj Pillai");
        assertThat(claim.getClaimant().isPolicyHolder()).isFalse();
        assertThat(claim.getPolicy().getPolicyNumber()).isEqualTo("P-SG");
        assertThat(claim.getPolicy().getHolderName()).isEqualTo("Asha Kumar");
    }

    @Test
    void unassignedClaimHasNoAdjuster() {
        assertThat(claimService.getClaim(find("UNASSIGNED").getId()).getAdjusterName()).isNull();
    }

    @Test
    void eventsAreNewestFirstAndOnlyForThatClaim() {
        Claim claim = find("LOW-OVERDUE");
        event(claim, ClaimEventType.CLAIM_CREATED, null, "NEW");
        event(find("LOW-SOON"), ClaimEventType.CLAIM_CREATED, null, "NEW");
        event(claim, ClaimEventType.STATUS_CHANGED, "NEW", "UNDER_REVIEW");
        em.flush();
        em.clear();

        List<ClaimEventDto> events = claimService.getClaimEvents(claim.getId());
        assertThat(events).extracting(ClaimEventDto::getEventType)
                .containsExactly(ClaimEventType.STATUS_CHANGED, ClaimEventType.CLAIM_CREATED);
        assertThat(events.get(0).getOldValue()).isEqualTo("NEW");
        assertThat(events.get(0).getCreatedByName()).isEqualTo("Mei Test");
    }

    @Test
    void unknownClaimIsNotFound() {
        assertThatThrownBy(() -> claimService.getClaim(-1)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> claimService.getClaimEvents(-1)).isInstanceOf(NotFoundException.class);
    }

    private Claim find(String claimNumber) {
        return em.getEntityManager()
                .createQuery("SELECT c FROM Claim c WHERE c.claimNumber = :number", Claim.class)
                .setParameter("number", claimNumber)
                .getSingleResult();
    }

    private void event(Claim claim, ClaimEventType type, String oldValue, String newValue) {
        em.persist(ClaimEvent.builder().claim(claim).eventType(type).oldValue(oldValue).newValue(newValue)
                .createdBy(mei).build());
    }

    private List<String> numbers(ClaimFilterDto filter, boolean mine) {
        filter.setMine(mine);
        return claimService.searchClaims(filter, FIRST_PAGE).getContent().stream()
                .map(ClaimListItemDto::getClaimNumber)
                .toList();
    }

    private User user(String email, String firstName) {
        return em.persist(User.builder().email(email).password("hash").firstName(firstName).lastName("Test")
                .role(UserRole.ADJUSTER).build());
    }

    private Policy policy(String number, PolicyType type, String market, String currency) {
        PolicyHolder holder = em.persist(PolicyHolder.builder().firstName("Asha").lastName("Kumar")
                .email("asha@example.com").createdBy(mei).updatedBy(mei).build());
        return em.persist(Policy.builder().policyNumber(number).policyHolder(holder).policyType(type).market(market)
                .currency(currency).coverageLimit(new BigDecimal("100000")).startDate(LocalDate.now().minusDays(100))
                .endDate(LocalDate.now().plusDays(100)).createdBy(mei).updatedBy(mei).build());
    }

    private void claim(String number, Policy policy, String firstName, String lastName, User adjuster,
                       ClaimStatus status, ClaimPriority priority, int dueInDays, String reserve, String paid) {
        Claimant claimant = em.persist(Claimant.builder().firstName(firstName).lastName(lastName)
                .createdBy(mei).updatedBy(mei).build());
        em.persist(Claim.builder().claimNumber(number).policy(policy).claimant(claimant).adjuster(adjuster)
                .status(status).priority(priority).incidentDate(LocalDate.now().minusDays(40))
                .reportedDate(LocalDate.now().minusDays(39)).dueDate(LocalDate.now().plusDays(dueInDays))
                .description("Test claim").currency(policy.getCurrency()).reserveAmount(new BigDecimal(reserve))
                .paidAmount(new BigDecimal(paid)).createdBy(mei).updatedBy(mei).build());
    }
}
