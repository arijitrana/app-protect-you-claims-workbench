package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.DocumentDto;
import com.protectyou.claimsworkbench.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/claims/{claimId}/documents")
@RequiredArgsConstructor
public class DocumentController {
    private final DocumentService documentService;

    @GetMapping
    public List<DocumentDto> getDocuments(@PathVariable long claimId) {
        return documentService.getDocuments(claimId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto addDocument(@PathVariable long claimId, @RequestPart MultipartFile file) {
        return documentService.addDocument(claimId, file);
    }

    @GetMapping("/{documentId}")
    public Resource download(@PathVariable long claimId, @PathVariable long documentId) {
        return documentService.getFile(claimId, documentId);
    }
}
