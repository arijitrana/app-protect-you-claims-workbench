package com.protectyou.claimsworkbench.dto;

import com.protectyou.claimsworkbench.enums.MessageStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {
    private long id;
    private String repairerName;
    private String messageText;
    private MessageStatus status;
    /** Failed attempts since the message was created or last retried. */
    private int retryCount;
    private LocalDateTime sentOn;
    private String createdByName;
    private LocalDateTime createdOn;
}
