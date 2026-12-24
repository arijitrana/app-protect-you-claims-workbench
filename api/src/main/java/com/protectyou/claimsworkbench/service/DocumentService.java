package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.dto.DocumentDto;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class DocumentService {
    private static final String NOT_AVAILABLE = "Documents are not available yet";

    public List<DocumentDto> getDocuments(long claimId) {
        // TODO: AWS S3 or any storage service integration
        throw new UnsupportedOperationException(NOT_AVAILABLE);
    }

    public DocumentDto addDocument(long claimId, MultipartFile file) {
        // TODO: AWS S3 or any storage service integration
        throw new UnsupportedOperationException(NOT_AVAILABLE);
    }

    public Resource getFile(long claimId, long documentId) {
        // TODO: AWS S3 or any storage service integration
        throw new UnsupportedOperationException(NOT_AVAILABLE);
    }
}
