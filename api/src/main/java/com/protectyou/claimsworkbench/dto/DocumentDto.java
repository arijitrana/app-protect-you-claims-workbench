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
public class DocumentDto {
    private long id;
    private String fileName;
    private String contentType;
    private long fileSize;
    private String createdByName;
    private LocalDateTime createdOn;
}
