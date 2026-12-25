package com.protectyou.claimsworkbench.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageRequestDto {
    @NotNull(message = "Repairer is required")
    private Long repairerId;
    @NotBlank(message = "Message is empty")
    @Size(max = 2000, message = "Message can have at most 2000 characters")
    private String messageText;
}
