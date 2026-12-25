package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.entity.RepairerMessage;
import com.protectyou.claimsworkbench.enums.MessageStatus;
import com.protectyou.claimsworkbench.respository.RepairerMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Sends pending messages in the background, so a slow or broken repairer system never blocks an adjuster.
 * Pending messages are kept in the database, so a restart does not lose them.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RepairerMessageSender {
    static final int MAX_ATTEMPTS = 3;

    private final RepairerMessageRepository repairerMessageRepository;
    private final RepairerGateway repairerGateway;

    @Scheduled(initialDelayString = "${app.repairer.send-interval}", fixedDelayString = "${app.repairer.send-interval}")
    public void sendPending() {
        repairerMessageRepository.findTop20ByStatusOrderById(MessageStatus.PENDING).forEach(this::send);
    }

    private void send(RepairerMessage message) {
        try {
            repairerGateway.send(message.getId(), message.getRepairer().getEmail(), message.getMessageText());
            message.setStatus(MessageStatus.SENT);
            message.setSentOn(LocalDateTime.now(ZoneId.systemDefault()));
        } catch (RuntimeException ex) {
            message.setRetryCount(message.getRetryCount() + 1);
            if (message.getRetryCount() >= MAX_ATTEMPTS) {
                message.setStatus(MessageStatus.FAILED);
            }
            log.warn("Repairer message {} failed, attempt {}: {}", message.getId(), message.getRetryCount(), ex.getMessage());
        }
        repairerMessageRepository.save(message);
    }
}
