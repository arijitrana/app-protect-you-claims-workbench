package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.MessageDto;
import com.protectyou.claimsworkbench.dto.MessageRequestDto;
import com.protectyou.claimsworkbench.dto.RepairerDto;
import com.protectyou.claimsworkbench.service.RepairerMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/claims/{claimId}")
@RequiredArgsConstructor
public class RepairerMessageController {
    private final RepairerMessageService repairerMessageService;

    @GetMapping("/repairers")
    public List<RepairerDto> getRepairers(@PathVariable long claimId) {
        return repairerMessageService.getRepairers(claimId);
    }

    @GetMapping("/messages")
    public List<MessageDto> getMessages(@PathVariable long claimId) {
        return repairerMessageService.getMessages(claimId);
    }

    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageDto addMessage(@PathVariable long claimId, @Valid @RequestBody MessageRequestDto request) {
        return repairerMessageService.addMessage(claimId, request);
    }

    @PostMapping("/messages/{messageId}/retry")
    public MessageDto retryMessage(@PathVariable long claimId, @PathVariable long messageId) {
        return repairerMessageService.retryMessage(claimId, messageId);
    }
}
