package com.protectyou.claimsworkbench.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteRequestDto {
    @NotBlank(message = "Note is empty")
    @Size(max = 4000, message = "Note can have at most 4000 characters")
    private String noteText;
}
