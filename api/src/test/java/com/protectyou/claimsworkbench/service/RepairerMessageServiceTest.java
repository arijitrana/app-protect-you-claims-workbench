package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.dto.MessageRequestDto;
import com.protectyou.claimsworkbench.entity.RepairerMessage;
import com.protectyou.claimsworkbench.enums.MessageStatus;
import com.protectyou.claimsworkbench.exception.CustomException;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.respository.ClaimRepository;
import com.protectyou.claimsworkbench.respository.RepairerMessageRepository;
import com.protectyou.claimsworkbench.respository.RepairerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Saving messages and choosing repairers is tested with a database in {@link ClaimChangeTest}. */
@ExtendWith(MockitoExtension.class)
class RepairerMessageServiceTest {
    @Mock
    private ClaimRepository claimRepository;
    @Mock
    private RepairerRepository repairerRepository;
    @Mock
    private RepairerMessageRepository repairerMessageRepository;
    @InjectMocks
    private RepairerMessageService repairerMessageService;

    @ParameterizedTest
    @EnumSource(value = MessageStatus.class, names = "FAILED", mode = EnumSource.Mode.EXCLUDE)
    void onlyAFailedMessageCanBeSentAgain(MessageStatus status) {
        RepairerMessage message = RepairerMessage.builder().id(7L).status(status).build();
        when(repairerMessageRepository.findByIdAndClaimId(7L, 3L)).thenReturn(Optional.of(message));

        assertThatThrownBy(() -> repairerMessageService.retryMessage(3, 7)).isInstanceOf(CustomException.class);
        assertThat(message.getStatus()).isEqualTo(status);
    }

    @Test
    void messageOfAnotherClaimIsNotFound() {
        when(repairerMessageRepository.findByIdAndClaimId(7L, 4L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> repairerMessageService.retryMessage(4, 7)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void unknownClaimIsNotFound() {
        when(claimRepository.getRequired(99L)).thenThrow(new NotFoundException("Claim 99 not found"));

        assertThatThrownBy(() -> repairerMessageService.getRepairers(99)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> repairerMessageService.getMessages(99)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> repairerMessageService.addMessage(99, new MessageRequestDto(1L, "Hello")))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(repairerRepository, repairerMessageRepository);
    }
}
