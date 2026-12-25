package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.entity.Document;
import com.protectyou.claimsworkbench.entity.User;
import com.protectyou.claimsworkbench.exception.CustomException;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.respository.ClaimEventRepository;
import com.protectyou.claimsworkbench.respository.ClaimRepository;
import com.protectyou.claimsworkbench.respository.DocumentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Saving and listing documents is tested with a database in {@link ClaimChangeTest}. */
@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {
    @Mock
    private ClaimRepository claimRepository;
    @Mock
    private ClaimEventRepository claimEventRepository;
    @Mock
    private DocumentRepository documentRepository;
    @InjectMocks
    private DocumentService documentService;

    @ParameterizedTest
    @CsvSource({"a.pdf, application/pdf", "a.jpg, image/jpeg", "a.png, image/png"})
    void allowedTypesAreAccepted(String fileName, String contentType) {
        when(documentRepository.save(any())).thenAnswer(call -> saved(call.getArgument(0)));

        assertThat(documentService.addDocument(3, file(fileName, contentType)).getContentType())
                .isEqualTo(contentType);
    }

    @Test
    void sameFileNameGetsItsOwnStoragePath() {
        when(documentRepository.save(any())).thenAnswer(call -> saved(call.getArgument(0)));

        documentService.addDocument(3, file("../a.pdf", "application/pdf"));
        documentService.addDocument(3, file("../a.pdf", "application/pdf"));

        ArgumentCaptor<Document> documents = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository, times(2)).save(documents.capture());
        assertThat(documents.getAllValues()).extracting(Document::getStoragePath)
                .doesNotHaveDuplicates()
                .allSatisfy(path -> assertThat(path).startsWith("claims/3/").doesNotContain("a.pdf", ".."));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 256})
    void fileNameLengthIsChecked(int length) {
        assertThatThrownBy(() -> documentService.addDocument(3, file("x".repeat(length), "application/pdf")))
                .isInstanceOf(CustomException.class).hasMessageContaining("File name");
        verifyNoInteractions(documentRepository, claimEventRepository);
    }

    @Test
    void fileWithoutATypeIsRefused() {
        assertThatThrownBy(() -> documentService.addDocument(3, file("a.pdf", null)))
                .isInstanceOf(CustomException.class);
        verifyNoInteractions(documentRepository, claimEventRepository);
    }

    @Test
    void documentsOfAnUnknownClaimAreNotFound() {
        when(claimRepository.getRequired(99L)).thenThrow(new NotFoundException("Claim 99 not found"));

        assertThatThrownBy(() -> documentService.getDocuments(99)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> documentService.addDocument(99, file("a.pdf", "application/pdf")))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(documentRepository, claimEventRepository);
    }

    @Test
    void downloadNeedsADocumentOfThatClaim() {
        when(documentRepository.existsByIdAndClaimId(7L, 3L)).thenReturn(false);

        assertThatThrownBy(() -> documentService.getFile(3, 7)).isInstanceOf(NotFoundException.class);
    }

    /** Replace this test when the S3 integration is added. */
    @Test
    void downloadIsNotAvailableYet() {
        when(documentRepository.existsByIdAndClaimId(7L, 3L)).thenReturn(true);

        assertThatThrownBy(() -> documentService.getFile(3, 7)).isInstanceOf(UnsupportedOperationException.class);
    }

    private MockMultipartFile file(String name, String contentType) {
        return new MockMultipartFile("file", name, contentType, "content".getBytes());
    }

    /** The database fills these when saving. */
    private Document saved(Document document) {
        document.setId(7L);
        document.setCreatedBy(User.builder().firstName("Mei").lastName("Tan").build());
        return document;
    }
}
