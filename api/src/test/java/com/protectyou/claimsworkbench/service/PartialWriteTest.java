package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.config.JpaAuditingConfig;
import com.protectyou.claimsworkbench.dto.StatusChangeDto;
import com.protectyou.claimsworkbench.entity.*;
import com.protectyou.claimsworkbench.enums.*;
import com.protectyou.claimsworkbench.respository.ClaimEventRepository;
import com.protectyou.claimsworkbench.respository.ClaimRepository;
import com.protectyou.claimsworkbench.respository.DocumentRepository;
import com.protectyou.claimsworkbench.util.UserInfoUtil;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

/**
 * When the second of two saves fails, the first must be undone.
 * The tests run without their own transaction, so the services really commit or roll back.
 */
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import({ClaimService.class, DocumentService.class, UserInfoUtil.class, JpaAuditingConfig.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@WithMockUser("mei@example.com")
class PartialWriteTest {
    @Autowired
    private ClaimService claimService;
    @Autowired
    private DocumentService documentService;
    @Autowired
    private DocumentRepository documentRepository;
    @MockitoSpyBean
    private ClaimRepository claimRepository;
    @MockitoSpyBean
    private ClaimEventRepository claimEventRepository;
    @Autowired
    private EntityManager em;
    @Autowired
    private TransactionTemplate transaction;

    private long claimId;

    @BeforeEach
    void setUp() {
        claimId = transaction.execute(status -> {
            em.persist(User.builder().email("mei@example.com").password("hash").firstName("Mei").lastName("Tan")
                    .role(UserRole.ADJUSTER).build());
            PolicyHolder holder = PolicyHolder.builder().firstName("Asha").lastName("Kumar")
                    .email("asha@example.com").build();
            em.persist(holder);
            Policy policy = Policy.builder().policyNumber("P-1").policyHolder(holder).policyType(PolicyType.MOTOR)
                    .market("SG").currency("SGD").coverageLimit(new BigDecimal("100000"))
                    .startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(100)).build();
            em.persist(policy);
            Claimant claimant = Claimant.builder().firstName("Ben").lastName("Lee").build();
            em.persist(claimant);
            Claim claim = Claim.builder().claimNumber("C-1").policy(policy).claimant(claimant)
                    .status(ClaimStatus.UNDER_REVIEW).incidentDate(LocalDate.now()).reportedDate(LocalDate.now())
                    .dueDate(LocalDate.now()).description("Test").currency("SGD")
                    .reserveAmount(new BigDecimal("1000.00")).paidAmount(BigDecimal.ZERO).build();
            em.persist(claim);
            return claim.getId();
        });
    }

    @AfterEach
    void cleanUp() {
        transaction.executeWithoutResult(status -> {
            for (String entity : new String[]{"ClaimEvent", "Document", "Claim", "Claimant", "Policy", "PolicyHolder", "User"}) {
                em.createQuery("delete from " + entity).executeUpdate();
            }
        });
    }

    @Test
    void historyIsNotSavedWhenTheStatusChangeFails() {
        doThrow(new IllegalStateException("database down")).when(claimRepository).saveAndFlush(any());

        assertThatThrownBy(() -> claimService.changeStatus(claimId,
                new StatusChangeDto(0L, ClaimStatus.APPROVED, null))).hasMessage("database down");

        assertThat(claimEventRepository.count()).isZero();
        assertThat(claimService.getClaim(claimId).getStatus()).isEqualTo(ClaimStatus.UNDER_REVIEW);
    }

    @Test
    void documentIsNotSavedWhenItsHistoryFails() {
        doThrow(new IllegalStateException("database down")).when(claimEventRepository).save(any());

        assertThatThrownBy(() -> documentService.addDocument(claimId,
                new MockMultipartFile("file", "a.pdf", "application/pdf", "content".getBytes())))
                .hasMessage("database down");

        assertThat(documentRepository.count()).isZero();
    }
}
