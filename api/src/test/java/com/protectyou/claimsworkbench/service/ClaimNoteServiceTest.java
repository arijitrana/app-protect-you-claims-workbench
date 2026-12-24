package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.respository.ClaimNoteRepository;
import com.protectyou.claimsworkbench.respository.ClaimRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Saving and listing notes is tested with a database in {@link ClaimChangeTest}. */
@ExtendWith(MockitoExtension.class)
class ClaimNoteServiceTest {
    @Mock
    private ClaimRepository claimRepository;
    @Mock
    private ClaimNoteRepository claimNoteRepository;
    @InjectMocks
    private ClaimNoteService claimNoteService;

    @Test
    void notesOfAnUnknownClaimAreNotFound() {
        when(claimRepository.getRequired(99L)).thenThrow(new NotFoundException("Claim 99 not found"));

        assertThatThrownBy(() -> claimNoteService.getNotes(99)).isInstanceOf(NotFoundException.class);
        verifyNoInteractions(claimNoteRepository);
    }
}
