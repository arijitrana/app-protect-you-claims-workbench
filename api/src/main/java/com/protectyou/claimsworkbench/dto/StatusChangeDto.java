package com.protectyou.claimsworkbench.dto;

import com.protectyou.claimsworkbench.enums.ClaimStatus;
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
public class StatusChangeDto {
    /** The version the user was looking at. */
    @NotNull(message = "Version is required")
    private Long version;
    @NotNull(message = "Status is required")
    private ClaimStatus status;
    /** Required when rejecting a claim. */
    @Size(max = 500, message = "Reason can have at most 500 characters")
    private String reason;
}
