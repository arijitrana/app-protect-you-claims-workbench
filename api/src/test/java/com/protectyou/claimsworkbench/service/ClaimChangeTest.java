package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.config.JpaAuditingConfig;
import com.protectyou.claimsworkbench.dto.*;
import com.protectyou.claimsworkbench.entity.*;
import com.protectyou.claimsworkbench.enums.*;
import com.protectyou.claimsworkbench.exception.ConflictException;
import com.protectyou.claimsworkbench.exception.CustomException;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.util.UserInfoUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

/** Everything that changes a claim: status, reserve, notes, documents and repairer messages. */
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import({ClaimService.class, ClaimNoteService.class, DocumentService.class, RepairerMessageService.class, RepairerMessageSender.class,
        UserInfoUtil.class, JpaAuditingConfig.class})
@WithMockUser("Mei@example.com")
class ClaimChangeTest {
    @Autowired
    private ClaimService claimService;
    @Autowired
    private ClaimNoteService claimNoteService;
    @Autowired
    private DocumentService documentService;
    @Autowired
    private RepairerMessageService repairerMessageService;
    @Autowired
    private RepairerMessageSender repairerMessageSender;
    @Autowired
    private TestEntityManager em;
    @MockitoBean
    private RepairerGateway repairerGateway;

    private User arun;
    private long claimId;

    @BeforeEach
    void setUp() {
        user("mei@example.com", "Mei");
        arun = user("arun@example.com", "Arun");
        PolicyHolder holder = em.persist(PolicyHolder.builder().firstName("Asha").lastName("Kumar")
                .email("asha@example.com").build());
        Policy policy = em.persist(Policy.builder().policyNumber("P-1").policyHolder(holder)
                .policyType(PolicyType.MOTOR).market("SG").currency("SGD").coverageLimit(new BigDecimal("100000"))
                .startDate(LocalDate.now().minusDays(100)).endDate(LocalDate.now().plusDays(100)).build());
        Claimant claimant = em.persist(Claimant.builder().firstName("Ben").lastName("Lee").build());
        claimId = em.persist(Claim.builder().claimNumber("C-1").policy(policy).claimant(claimant).adjuster(arun)
                .status(ClaimStatus.UNDER_REVIEW).incidentDate(LocalDate.now()).reportedDate(LocalDate.now())
                .dueDate(LocalDate.now()).description("Test").currency("SGD").reserveAmount(new BigDecimal("1000.00"))
                .paidAmount(new BigDecimal("400.00")).build()).getId();
        em.flush();
        em.clear();
    }

    @Test
    void statusChangeIsSavedWithItsHistory() {
        ClaimDetailDto changed = claimService.changeStatus(claimId, status(0, ClaimStatus.APPROVED, " Covered "));
        em.clear();

        assertThat(changed.getVersion()).isEqualTo(1);
        assertThat(changed.getNextStatuses()).containsExactly(ClaimStatus.SETTLED);
        assertThat(claimService.getClaim(claimId).getStatus()).isEqualTo(ClaimStatus.APPROVED);
        assertThat(claimService.getClaimEvents(claimId)).singleElement().satisfies(event -> {
            assertThat(event.getOldValue()).isEqualTo("UNDER_REVIEW");
            assertThat(event.getNewValue()).isEqualTo("APPROVED");
            assertThat(event.getReason()).isEqualTo("Covered");
            assertThat(event.getCreatedByName()).isEqualTo("Mei Test");
        });
    }

    @Test
    void changeBasedOnOldDataIsRejectedAndLeavesNoHistory() {
        claimService.changeStatus(claimId, status(0, ClaimStatus.AWAITING_INFO, null));
        assertThatThrownBy(() -> claimService.changeStatus(claimId, status(0, ClaimStatus.UNDER_REVIEW, null)))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> claimService.changeReserve(claimId, reserve(0, "2000")))
                .isInstanceOf(ConflictException.class);
        assertThat(claimService.getClaimEvents(claimId)).hasSize(1);
    }

    @Test
    void stepsCannotBeSkippedAndRejectionNeedsAReason() {
        assertThatThrownBy(() -> claimService.changeStatus(claimId, status(0, ClaimStatus.CLOSED, "Done")))
                .isInstanceOf(CustomException.class);
        assertThatThrownBy(() -> claimService.changeStatus(claimId, status(0, ClaimStatus.REJECTED, " ")))
                .isInstanceOf(CustomException.class);
        assertThat(claimService.getClaimEvents(claimId)).isEmpty();
    }

    @Test
    void reserveChangeUpdatesOutstandingAmount() {
        ClaimDetailDto changed = claimService.changeReserve(claimId, reserve(0, "1500.5"));
        assertThat(changed.getOutstandingAmount()).isEqualByComparingTo("1100.50");
        assertThat(claimService.getClaimEvents(claimId)).singleElement().satisfies(event -> {
            assertThat(event.getOldValue()).isEqualTo("1000.00");
            assertThat(event.getNewValue()).isEqualTo("1500.50");
        });
    }

    @Test
    void reserveCannotGoBelowPaidOrChangeOnASettledClaim() {
        assertThatThrownBy(() -> claimService.changeReserve(claimId, reserve(0, "399.99")))
                .isInstanceOf(CustomException.class);
        claimService.changeStatus(claimId, status(0, ClaimStatus.APPROVED, null));
        claimService.changeStatus(claimId, status(1, ClaimStatus.SETTLED, null));
        assertThatThrownBy(() -> claimService.changeReserve(claimId, reserve(2, "2000")))
                .isInstanceOf(CustomException.class);
    }

    @Test
    void reserveCanEqualThePaidAmountButMustChange() {
        assertThatThrownBy(() -> claimService.changeReserve(claimId, reserve(0, "1000")))
                .isInstanceOf(CustomException.class);
        assertThat(claimService.changeReserve(claimId, reserve(0, "400")).getOutstandingAmount()).isZero();
    }

    @Test
    void rejectedClaimCanBeReviewedAgain() {
        claimService.changeStatus(claimId, status(0, ClaimStatus.REJECTED, "Not covered"));
        ClaimDetailDto reopened = claimService.changeStatus(claimId, status(1, ClaimStatus.UNDER_REVIEW, " "));

        assertThat(reopened.getStatus()).isEqualTo(ClaimStatus.UNDER_REVIEW);
        assertThat(claimService.getClaimEvents(claimId)).extracting(ClaimEventDto::getReason)
                .containsExactly(null, "Not covered");
    }

    @Test
    void unknownClaimCannotBeChanged() {
        assertThatThrownBy(() -> claimService.changeStatus(-1, status(0, ClaimStatus.APPROVED, null)))
                .isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> claimService.changeReserve(-1, reserve(0, "2000")))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void notesAreNewestFirst() {
        claimNoteService.addNote(claimId, new NoteRequestDto("First"));
        claimNoteService.addNote(claimId, new NoteRequestDto(" Second "));
        assertThat(claimNoteService.getNotes(claimId)).extracting(NoteDto::getNoteText)
                .containsExactly("Second", "First");
        assertThatThrownBy(() -> claimNoteService.addNote(-1, new NoteRequestDto("Lost")))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void documentDetailsAreSavedWithTheirHistory() {
        DocumentDto saved = documentService.addDocument(claimId, file("quote.pdf", "application/pdf", "content"));
        em.flush();
        em.clear();

        assertThat(documentService.getDocuments(claimId)).singleElement().satisfies(document -> {
            assertThat(document.getId()).isEqualTo(saved.getId());
            assertThat(document.getFileName()).isEqualTo("quote.pdf");
            assertThat(document.getFileSize()).isEqualTo(7);
            assertThat(document.getCreatedByName()).isEqualTo("Mei Test");
        });
        assertThat(claimService.getClaimEvents(claimId)).singleElement()
                .satisfies(event -> assertThat(event.getNewValue()).isEqualTo("quote.pdf"));
    }

    @Test
    void emptyAndUnsupportedFilesAreRefused() {
        assertThatThrownBy(() -> documentService.addDocument(claimId, file("a.pdf", "application/pdf", "")))
                .isInstanceOf(CustomException.class);
        assertThatThrownBy(() -> documentService.addDocument(claimId, file("a.exe", "application/octet-stream", "x")))
                .isInstanceOf(CustomException.class);
        assertThat(documentService.getDocuments(claimId)).isEmpty();
    }

    @Test
    void onlyMatchingActiveRepairersCanBeMessaged() {
        Repairer match = repairer("Match", PolicyType.MOTOR, "SG", true);
        repairer("Inactive", PolicyType.MOTOR, "SG", false);
        repairer("Other type", PolicyType.PROPERTY, "SG", true);
        Repairer otherMarket = repairer("Other market", PolicyType.MOTOR, "TH", true);

        assertThat(repairerMessageService.getRepairers(claimId)).extracting(RepairerDto::getId)
                .containsExactly(match.getId());
        assertThatThrownBy(() -> repairerMessageService.addMessage(claimId,
                new MessageRequestDto(otherMarket.getId(), "Hello"))).isInstanceOf(CustomException.class);
    }

    @Test
    void messageIsSavedAsPendingThenSent() {
        MessageDto message = addMessage();
        assertThat(message.getStatus()).isEqualTo(MessageStatus.PENDING);

        repairerMessageSender.sendPending();

        verify(repairerGateway).send(message.getId(), "garage@example.com", "Please quote");
        assertThat(onlyMessage().getStatus()).isEqualTo(MessageStatus.SENT);
        assertThat(onlyMessage().getSentOn()).isNotNull();
    }

    @Test
    void messageFailsAfterThreeAttemptsAndCanBeRetried() {
        doThrow(new IllegalStateException("down")).when(repairerGateway).send(anyLong(), any(), any());
        long id = addMessage().getId();

        repairerMessageSender.sendPending();
        repairerMessageSender.sendPending();
        assertThat(onlyMessage().getStatus()).isEqualTo(MessageStatus.PENDING);
        repairerMessageSender.sendPending();
        assertThat(onlyMessage().getStatus()).isEqualTo(MessageStatus.FAILED);

        assertThat(repairerMessageService.retryMessage(claimId, id).getStatus()).isEqualTo(MessageStatus.PENDING);
        assertThat(onlyMessage().getRetryCount()).isZero();
        assertThatThrownBy(() -> repairerMessageService.retryMessage(claimId, id)).isInstanceOf(CustomException.class);
    }

    private MockMultipartFile file(String name, String contentType, String content) {
        return new MockMultipartFile("file", name, contentType, content.getBytes());
    }

    private MessageDto addMessage() {
        long repairerId = repairer("Garage", PolicyType.MOTOR, "SG", true).getId();
        return repairerMessageService.addMessage(claimId, new MessageRequestDto(repairerId, "Please quote"));
    }

    private MessageDto onlyMessage() {
        List<MessageDto> messages = repairerMessageService.getMessages(claimId);
        assertThat(messages).hasSize(1);
        return messages.get(0);
    }

    private StatusChangeDto status(long version, ClaimStatus status, String reason) {
        return new StatusChangeDto(version, status, reason);
    }

    private ReserveChangeDto reserve(long version, String amount) {
        return new ReserveChangeDto(version, new BigDecimal(amount), "New quote");
    }

    private User user(String email, String firstName) {
        return em.persist(User.builder().email(email).password("hash").firstName(firstName).lastName("Test")
                .role(UserRole.ADJUSTER).build());
    }

    private Repairer repairer(String name, PolicyType type, String market, boolean active) {
        return em.persist(Repairer.builder().name(name).repairerType(type).market(market).activeFlag(active)
                .email(name.toLowerCase() + "@example.com").build());
    }
}
