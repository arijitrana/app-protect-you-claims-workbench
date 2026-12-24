package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.ClaimFilterDto;
import com.protectyou.claimsworkbench.dto.ClaimListItemDto;
import com.protectyou.claimsworkbench.dto.PageDto;
import com.protectyou.claimsworkbench.dto.WorkloadSummaryDto;
import com.protectyou.claimsworkbench.service.ClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/workload/summary")
    public WorkloadSummaryDto getWorkloadSummary(@RequestParam(defaultValue = "true") boolean mine) {
        return claimService.getWorkloadSummary(mine);
    }
}
