package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.*;
import com.protectyou.claimsworkbench.service.ClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ClaimController {
    private final ClaimService claimService;

    @PostMapping("/claims/search")
    public PageDto<ClaimListItemDto> searchClaims(@RequestBody ClaimFilterDto filter,
                                                  @PageableDefault Pageable pageable) {
        return claimService.searchClaims(filter, pageable);
    }

    @GetMapping("/claims/{id}")
    public ClaimDetailDto getClaim(@PathVariable long id) {
        return claimService.getClaim(id);
    }

    @GetMapping("/claims/{id}/events")
    public List<ClaimEventDto> getClaimEvents(@PathVariable long id) {
        return claimService.getClaimEvents(id);
    }

    @GetMapping("/workload/summary")
    public WorkloadSummaryDto getWorkloadSummary(@RequestParam(defaultValue = "true") boolean mine) {
        return claimService.getWorkloadSummary(mine);
    }
}
