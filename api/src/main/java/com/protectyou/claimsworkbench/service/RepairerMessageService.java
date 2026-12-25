package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.dto.MessageDto;
import com.protectyou.claimsworkbench.dto.MessageRequestDto;
import com.protectyou.claimsworkbench.dto.RepairerDto;
import com.protectyou.claimsworkbench.entity.Claim;
import com.protectyou.claimsworkbench.entity.Repairer;
import com.protectyou.claimsworkbench.entity.RepairerMessage;
import com.protectyou.claimsworkbench.enums.MessageStatus;
import com.protectyou.claimsworkbench.exception.CustomException;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.respository.ClaimRepository;
import com.protectyou.claimsworkbench.respository.RepairerMessageRepository;
import com.protectyou.claimsworkbench.respository.RepairerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RepairerMessageService {
    private final ClaimRepository claimRepository;
    private final RepairerRepository repairerRepository;
    private final RepairerMessageRepository repairerMessageRepository;

    /**
     * Active repairers that handle this type of claim in its market
     */
    @Transactional(readOnly = true)
    public List<RepairerDto> getRepairers(long claimId) {
        return findRepairers(claimRepository.getRequired(claimId)).stream()
                .map(repairer -> RepairerDto.builder()
                        .id(repairer.getId())
                        .name(repairer.getName())
                        .email(repairer.getEmail())
                        .phone(repairer.getPhone())
                        .build())
                .toList();
    }

    public List<MessageDto> getMessages(long claimId) {
        claimRepository.getRequired(claimId);
        return repairerMessageRepository.findByClaimIdOrderByCreatedOnDescIdDesc(claimId).stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * Only saves the message as pending. {@link RepairerMessageSender} delivers it.
     */
    @Transactional
    public MessageDto addMessage(long claimId, MessageRequestDto request) {
        Claim claim = claimRepository.getRequired(claimId);
        Repairer repairer = findRepairers(claim).stream()
                .filter(candidate -> candidate.getId().equals(request.getRepairerId()))
                .findFirst()
                .orElseThrow(() -> new CustomException("This repairer is not available for this claim"));
        return toDto(repairerMessageRepository.save(RepairerMessage.builder()
                .claim(claim)
                .repairer(repairer)
                .messageText(request.getMessageText().strip())
                .build()));
    }

    @Transactional
    public MessageDto retryMessage(long claimId, long messageId) {
        RepairerMessage message = repairerMessageRepository.findByIdAndClaimId(messageId, claimId)
                .orElseThrow(() -> new NotFoundException("Message %d not found".formatted(messageId)));
        if (message.getStatus() != MessageStatus.FAILED) {
            throw new CustomException("Only a failed message can be sent again");
        }
        message.setStatus(MessageStatus.PENDING);
        message.setRetryCount(0);
        return toDto(message);
    }

    private List<Repairer> findRepairers(Claim claim) {
        return repairerRepository.findByRepairerTypeAndMarketAndActiveFlagTrueOrderByName(
                claim.getPolicy().getPolicyType(), claim.getPolicy().getMarket());
    }

    private MessageDto toDto(RepairerMessage message) {
        return MessageDto.builder()
                .id(message.getId())
                .repairerName(message.getRepairer().getName())
                .messageText(message.getMessageText())
                .status(message.getStatus())
                .retryCount(message.getRetryCount())
                .sentOn(message.getSentOn())
                .createdByName(message.getCreatedBy().getFullName())
                .createdOn(message.getCreatedOn())
                .build();
    }
}
