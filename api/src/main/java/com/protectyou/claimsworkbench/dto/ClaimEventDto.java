package com.protectyou.claimsworkbench.dto;

import com.protectyou.claimsworkbench.enums.ClaimEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimEventDto {
    private long id;
    private ClaimEventType eventType;
    private String oldValue;
    private String newValue;
    private String reason;
    private String createdByName;
    private LocalDateTime createdOn;
}
