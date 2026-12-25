package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.dto.DocumentDto;
import com.protectyou.claimsworkbench.entity.Claim;
import com.protectyou.claimsworkbench.entity.ClaimEvent;
import com.protectyou.claimsworkbench.entity.Document;
import com.protectyou.claimsworkbench.enums.ClaimEventType;
import com.protectyou.claimsworkbench.exception.CustomException;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.respository.ClaimEventRepository;
import com.protectyou.claimsworkbench.respository.ClaimRepository;
import com.protectyou.claimsworkbench.respository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {
    private static final Set<String> CONTENT_TYPES = Set.of("application/pdf", "image/jpeg", "image/png");
    private static final int MAX_FILE_NAME_LENGTH = 255;

    private final ClaimRepository claimRepository;
    private final ClaimEventRepository claimEventRepository;
    private final DocumentRepository documentRepository;

    public List<DocumentDto> getDocuments(long claimId) {
        claimRepository.getRequired(claimId);
        return documentRepository.findByClaimIdOrderByCreatedOnDescIdDesc(claimId).stream().map(this::toDto).toList();
    }

    /**
     * Saves the document details and the history entry together. The file itself is not stored yet.
     */
    @Transactional
    public DocumentDto addDocument(long claimId, MultipartFile file) {
        Claim claim = claimRepository.getRequired(claimId);
        validate(file);
        String storagePath = "claims/%d/%s".formatted(claimId, UUID.randomUUID());

        // TODO: S3 integration pending - upload the file to storagePath

        Document document = documentRepository.save(Document.builder()
                .claim(claim)
                .fileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .storagePath(storagePath)
                .build());
        claimEventRepository.save(ClaimEvent.builder()
                .claim(claim)
                .eventType(ClaimEventType.DOCUMENT_ADDED)
                .newValue(document.getFileName())
                .build());
        return toDto(document);
    }

    public Resource getFile(long claimId, long documentId) {
        if (!documentRepository.existsByIdAndClaimId(documentId, claimId)) {
            throw new NotFoundException("Document %d not found".formatted(documentId));
        }
        // TODO: S3 integration pending - download the file from its storagePath
        throw new UnsupportedOperationException("Document download is not available yet");
    }

    private void validate(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (!StringUtils.hasText(fileName) || fileName.length() > MAX_FILE_NAME_LENGTH) {
            throw new CustomException("File name must have 1 to %d characters".formatted(MAX_FILE_NAME_LENGTH));
        }
        if (file.isEmpty()) {
            throw new CustomException("The file is empty");
        }
        if (file.getContentType() == null || !CONTENT_TYPES.contains(file.getContentType())) {
            throw new CustomException("Only PDF, JPEG and PNG files can be attached");
        }
    }

    private DocumentDto toDto(Document document) {
        return DocumentDto.builder()
                .id(document.getId())
                .fileName(document.getFileName())
                .contentType(document.getContentType())
                .fileSize(document.getFileSize())
                .createdByName(document.getCreatedBy().getFullName())
                .createdOn(document.getCreatedOn())
                .build();
    }
}
