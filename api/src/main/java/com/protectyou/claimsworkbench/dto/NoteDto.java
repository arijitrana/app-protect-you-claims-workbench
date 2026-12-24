package com.protectyou.claimsworkbench.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteDto {
    private long id;
    private String noteText;
    private String createdByName;
    private LocalDateTime createdOn;
}
