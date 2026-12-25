package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.entity.Repairer;
import com.protectyou.claimsworkbench.entity.RepairerMessage;
import com.protectyou.claimsworkbench.enums.MessageStatus;
import com.protectyou.claimsworkbench.respository.RepairerMessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepairerMessageSenderTest {
    @Mock
    private RepairerMessageRepository repairerMessageRepository;
    @Mock
    private RepairerGateway repairerGateway;
    @InjectMocks
    private RepairerMessageSender repairerMessageSender;

    @Test
    void oneFailedMessageDoesNotStopTheOthers() {
        RepairerMessage first = message(1, 0);
        RepairerMessage second = message(2, 0);
        pending(first, second);
        doThrow(new IllegalStateException("down")).when(repairerGateway).send(1, "garage@example.com", "Please quote");

        repairerMessageSender.sendPending();

        assertThat(first.getStatus()).isEqualTo(MessageStatus.PENDING);
        assertThat(first.getRetryCount()).isEqualTo(1);
        assertThat(first.getSentOn()).isNull();
        assertThat(second.getStatus()).isEqualTo(MessageStatus.SENT);
        assertThat(second.getSentOn()).isNotNull();
        verify(repairerMessageRepository).save(first);
        verify(repairerMessageRepository).save(second);
    }

    @Test
    void lastAttemptCanStillSucceed() {
        RepairerMessage message = message(1, RepairerMessageSender.MAX_ATTEMPTS - 1);
        pending(message);

        repairerMessageSender.sendPending();

        assertThat(message.getStatus()).isEqualTo(MessageStatus.SENT);
    }

    @Test
    void lastFailedAttemptMarksTheMessageAsFailed() {
        RepairerMessage message = message(1, RepairerMessageSender.MAX_ATTEMPTS - 1);
        pending(message);
        doThrow(new IllegalStateException("down")).when(repairerGateway).send(1, "garage@example.com", "Please quote");

        repairerMessageSender.sendPending();

        assertThat(message.getStatus()).isEqualTo(MessageStatus.FAILED);
        assertThat(message.getRetryCount()).isEqualTo(RepairerMessageSender.MAX_ATTEMPTS);
        verify(repairerMessageRepository).save(message);
    }

    @Test
    void nothingIsSentWithoutPendingMessages() {
        pending();

        repairerMessageSender.sendPending();

        verifyNoInteractions(repairerGateway);
    }

    private void pending(RepairerMessage... messages) {
        when(repairerMessageRepository.findTop20ByStatusOrderById(MessageStatus.PENDING)).thenReturn(List.of(messages));
    }

    private RepairerMessage message(long id, int retryCount) {
        return RepairerMessage.builder().id(id).messageText("Please quote").status(MessageStatus.PENDING)
                .retryCount(retryCount).repairer(Repairer.builder().email("garage@example.com").build()).build();
    }
}
