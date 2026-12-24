package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.NoteDto;
import com.protectyou.claimsworkbench.dto.NoteRequestDto;
import com.protectyou.claimsworkbench.service.ClaimNoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/claims/{claimId}/notes")
@RequiredArgsConstructor
public class ClaimNoteController {
    private final ClaimNoteService claimNoteService;

    @GetMapping
    public List<NoteDto> getNotes(@PathVariable long claimId) {
        return claimNoteService.getNotes(claimId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteDto addNote(@PathVariable long claimId, @Valid @RequestBody NoteRequestDto request) {
        return claimNoteService.addNote(claimId, request);
    }
}
