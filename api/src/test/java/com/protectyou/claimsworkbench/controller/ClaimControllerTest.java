package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.*;
import com.protectyou.claimsworkbench.entity.Claim;
import com.protectyou.claimsworkbench.enums.ClaimEventType;
import com.protectyou.claimsworkbench.enums.ClaimStatus;
import com.protectyou.claimsworkbench.exception.ConflictException;
import com.protectyou.claimsworkbench.exception.CustomException;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.service.ClaimService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClaimController.class)
@ControllerTest
class ClaimControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ClaimService claimService;

    @Test
    void searchPassesFiltersPagingAndSorting() throws Exception {
        ClaimListItemDto item = ClaimListItemDto.builder().id(3).claimNumber("CLM-1001")
                .dueDate(LocalDate.of(2026, 12, 31)).outstandingAmount(new BigDecimal("5000.00")).build();
        when(claimService.searchClaims(any(), any())).thenReturn(PageDto.<ClaimListItemDto>builder()
                .content(List.of(item)).page(1).size(5).totalElements(6).totalPages(2).build());

        mockMvc.perform(post("/api/v1/claims/search?page=1&size=5&sort=dueDate,desc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"mine": false, "status": "NEW", "market": "SG", "search": "ben"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].claimNumber").value("CLM-1001"))
                .andExpect(jsonPath("$.content[0].dueDate").value("2026-12-31"))
                .andExpect(jsonPath("$.content[0].outstandingAmount").value(5000.00))
                .andExpect(jsonPath("$.totalElements").value(6));

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(claimService).searchClaims(eq(ClaimFilterDto.builder().mine(false).status(ClaimStatus.NEW)
                .market("SG").search("ben").build()), pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isEqualTo(1);
        assertThat(pageable.getValue().getPageSize()).isEqualTo(5);
        assertThat(pageable.getValue().getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "dueDate"));
    }

    @Test
    void searchDefaultsToTheFirstTenClaims() throws Exception {
        mockMvc.perform(post("/api/v1/claims/search").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(claimService).searchClaims(eq(new ClaimFilterDto()), pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isZero();
        assertThat(pageable.getValue().getPageSize()).isEqualTo(10);
        assertThat(pageable.getValue().getSort().isUnsorted()).isTrue();
    }

    @Test
    void searchRefusesAnUnknownStatus() throws Exception {
        mockMvc.perform(post("/api/v1/claims/search").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"UNKNOWN\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(claimService);
    }

    @Test
    void claimDetailsAreReturned() throws Exception {
        when(claimService.getClaim(3)).thenReturn(claim(ClaimStatus.UNDER_REVIEW, 4));

        mockMvc.perform(get("/api/v1/claims/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimNumber").value("CLM-1001"))
                .andExpect(jsonPath("$.nextStatuses[0]").value("AWAITING_INFO"))
                .andExpect(jsonPath("$.claimant.policyHolder").value(true))
                .andExpect(jsonPath("$.version").value(4));
    }

    @Test
    void unknownClaimIsNotFound() throws Exception {
        when(claimService.getClaim(99)).thenThrow(new NotFoundException("Claim 99 not found"));

        mockMvc.perform(get("/api/v1/claims/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Claim 99 not found"));
    }

    @Test
    void claimIdMustBeANumber() throws Exception {
        mockMvc.perform(get("/api/v1/claims/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value for 'id'"));
    }

    @Test
    void eventsAreReturned() throws Exception {
        when(claimService.getClaimEvents(3)).thenReturn(List.of(ClaimEventDto.builder().id(1)
                .eventType(ClaimEventType.STATUS_CHANGED).oldValue("NEW").newValue("UNDER_REVIEW")
                .createdByName("Mei Tan").createdOn(LocalDateTime.of(2026, 12, 25, 9, 30)).build()));

        mockMvc.perform(get("/api/v1/claims/3/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventType").value("STATUS_CHANGED"))
                .andExpect(jsonPath("$[0].createdOn").value("2026-12-25T09:30:00"));
    }

    @Test
    void statusChangeReturnsTheUpdatedClaim() throws Exception {
        when(claimService.changeStatus(3, new StatusChangeDto(4L, ClaimStatus.APPROVED, "Covered")))
                .thenReturn(claim(ClaimStatus.APPROVED, 5));

        mockMvc.perform(post("/api/v1/claims/3/transitions").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"version": 4, "status": "APPROVED", "reason": "Covered"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.version").value(5));
    }

    @Test
    void changeBasedOnOldDataIsAConflict() throws Exception {
        when(claimService.changeStatus(anyLong(), any())).thenThrow(new ConflictException("Reload it"));

        mockMvc.perform(post("/api/v1/claims/3/transitions").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"version": 1, "status": "APPROVED"}"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Reload it"));
    }

    @Test
    void twoChangesAtTheSameMomentAreAConflict() throws Exception {
        when(claimService.changeReserve(anyLong(), any()))
                .thenThrow(new ObjectOptimisticLockingFailureException(Claim.class, 3L));

        mockMvc.perform(put("/api/v1/claims/3/reserve").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"version": 1, "reserveAmount": 100, "reason": "Quote"}"""))
                .andExpect(status().isConflict());
    }

    @Test
    void refusedStatusChangeIsABadRequest() throws Exception {
        when(claimService.changeStatus(anyLong(), any())).thenThrow(new CustomException("Not allowed"));

        mockMvc.perform(post("/api/v1/claims/3/transitions").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"version": 1, "status": "CLOSED"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Not allowed"));
    }

    @Test
    void statusChangeNeedsVersionAndStatus() throws Exception {
        mockMvc.perform(post("/api/v1/claims/3/transitions").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message.length()").value(2));
        verifyNoInteractions(claimService);
    }

    @Test
    void reserveChangeReturnsTheUpdatedClaim() throws Exception {
        when(claimService.changeReserve(3, new ReserveChangeDto(4L, new BigDecimal("1500.50"), "Quote")))
                .thenReturn(claim(ClaimStatus.UNDER_REVIEW, 5));

        mockMvc.perform(put("/api/v1/claims/3/reserve").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"version": 4, "reserveAmount": 1500.50, "reason": "Quote"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(5));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"reserveAmount\": 100, \"reason\": \"Quote\"}",
            "{\"version\": 1, \"reason\": \"Quote\"}",
            "{\"version\": 1, \"reserveAmount\": -1, \"reason\": \"Quote\"}",
            "{\"version\": 1, \"reserveAmount\": 10.555, \"reason\": \"Quote\"}",
            "{\"version\": 1, \"reserveAmount\": 100, \"reason\": \" \"}"
    })
    void invalidReserveChangeIsRefused(String body) throws Exception {
        mockMvc.perform(put("/api/v1/claims/3/reserve").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message.length()").value(1));
        verifyNoInteractions(claimService);
    }

    @Test
    void summaryShowsOwnClaimsUnlessAskedForAll() throws Exception {
        when(claimService.getWorkloadSummary(true)).thenReturn(WorkloadSummaryDto.builder().openClaims(5)
                .overdueClaims(2).outstanding(List.of(
                        new WorkloadSummaryDto.OutstandingDto("SGD", new BigDecimal("69900.00")))).build());

        mockMvc.perform(get("/api/v1/workload/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openClaims").value(5))
                .andExpect(jsonPath("$.outstanding[0].currency").value("SGD"));
        mockMvc.perform(get("/api/v1/workload/summary?mine=false")).andExpect(status().isOk());
        verify(claimService).getWorkloadSummary(false);
    }

    @Test
    void unexpectedErrorDoesNotLeakDetails() throws Exception {
        when(claimService.getClaim(3)).thenThrow(new IllegalStateException("secret detail"));

        mockMvc.perform(get("/api/v1/claims/3"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Facing issues while processing your request"));
    }

    @Test
    @WithAnonymousUser
    void loginIsRequired() throws Exception {
        mockMvc.perform(get("/api/v1/claims/3")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/claims/search").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(claimService);
    }

    private ClaimDetailDto claim(ClaimStatus status, long version) {
        return ClaimDetailDto.builder().id(3).claimNumber("CLM-1001").status(status)
                .nextStatuses(status.nextStatuses()).version(version)
                .claimant(ClaimDetailDto.ClaimantDto.builder().name("Ben Lee").policyHolder(true).build())
                .build();
    }
}
