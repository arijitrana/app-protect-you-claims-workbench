package com.protectyou.claimsworkbench.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReserveChangeDto {
    /** The version the user was looking at. */
    @NotNull(message = "Version is required")
    private Long version;
    @NotNull(message = "Reserve amount is required")
    @PositiveOrZero(message = "Reserve amount cannot be negative")
    @Digits(integer = 13, fraction = 2, message = "Reserve amount can have at most 13 digits and 2 decimals")
    private BigDecimal reserveAmount;
    @NotBlank(message = "Reason is required")
    @Size(max = 500, message = "Reason can have at most 500 characters")
    private String reason;
}
