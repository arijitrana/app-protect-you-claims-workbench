package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.dto.NoteDto;
import com.protectyou.claimsworkbench.dto.NoteRequestDto;
import com.protectyou.claimsworkbench.entity.ClaimNote;
import com.protectyou.claimsworkbench.respository.ClaimNoteRepository;
import com.protectyou.claimsworkbench.respository.ClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClaimNoteService {
    private final ClaimRepository claimRepository;
    private final ClaimNoteRepository claimNoteRepository;

    public List<NoteDto> getNotes(long claimId) {
        claimRepository.getRequired(claimId);
        return claimNoteRepository.findByClaimIdOrderByCreatedOnDescIdDesc(claimId).stream().map(this::toDto).toList();
    }

    @Transactional
    public NoteDto addNote(long claimId, NoteRequestDto request) {
        return toDto(claimNoteRepository.save(ClaimNote.builder()
                .claim(claimRepository.getRequired(claimId))
                .noteText(request.getNoteText().strip())
                .build()));
    }

    private NoteDto toDto(ClaimNote note) {
        return NoteDto.builder()
                .id(note.getId())
                .noteText(note.getNoteText())
                .createdByName(note.getCreatedBy().getFullName())
                .createdOn(note.getCreatedOn())
                .build();
    }
}
