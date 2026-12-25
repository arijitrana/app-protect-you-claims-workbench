package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.DocumentDto;
import com.protectyou.claimsworkbench.exception.CustomException;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.service.DocumentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DocumentController.class)
@ControllerTest
class DocumentControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private DocumentService documentService;

    private final MockMultipartFile file =
            new MockMultipartFile("file", "quote.pdf", "application/pdf", "content".getBytes());

    @Test
    void documentsAreReturned() throws Exception {
        when(documentService.getDocuments(3)).thenReturn(List.of(document()));

        mockMvc.perform(get("/api/v1/claims/3/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fileName").value("quote.pdf"))
                .andExpect(jsonPath("$[0].storagePath").doesNotExist());
    }

    @Test
    void addedDocumentIsReturned() throws Exception {
        when(documentService.addDocument(3, file)).thenReturn(document());

        mockMvc.perform(multipart("/api/v1/claims/3/documents").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void uploadNeedsAFile() throws Exception {
        mockMvc.perform(multipart("/api/v1/claims/3/documents"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("'file' is required"));
        verifyNoInteractions(documentService);
    }

    @Test
    void refusedFileIsABadRequest() throws Exception {
        when(documentService.addDocument(eq(3L), any())).thenThrow(new CustomException("The file is empty"));

        mockMvc.perform(multipart("/api/v1/claims/3/documents").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The file is empty"));
    }

    @Test
    void downloadReturnsTheFile() throws Exception {
        when(documentService.getFile(3, 7)).thenReturn(new ByteArrayResource("content".getBytes()));

        mockMvc.perform(get("/api/v1/claims/3/documents/7"))
                .andExpect(status().isOk())
                .andExpect(content().bytes("content".getBytes()));
    }

    @Test
    void downloadWithoutStorageIsNotImplemented() throws Exception {
        when(documentService.getFile(3, 7)).thenThrow(new UnsupportedOperationException("Not available yet"));

        mockMvc.perform(get("/api/v1/claims/3/documents/7"))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.message").value("Not available yet"));
    }

    @Test
    void unknownDocumentIsNotFound() throws Exception {
        when(documentService.getFile(3, 99)).thenThrow(new NotFoundException("Document 99 not found"));

        mockMvc.perform(get("/api/v1/claims/3/documents/99")).andExpect(status().isNotFound());
    }

    @Test
    @WithAnonymousUser
    void loginIsRequired() throws Exception {
        mockMvc.perform(multipart("/api/v1/claims/3/documents").file(file)).andExpect(status().isUnauthorized());
        verifyNoInteractions(documentService);
    }

    private DocumentDto document() {
        return DocumentDto.builder().id(7).fileName("quote.pdf").contentType("application/pdf").fileSize(7).build();
    }
}
