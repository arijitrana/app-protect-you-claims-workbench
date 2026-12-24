package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.NoteDto;
import com.protectyou.claimsworkbench.dto.NoteRequestDto;
import com.protectyou.claimsworkbench.exception.NotFoundException;
import com.protectyou.claimsworkbench.service.ClaimNoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClaimNoteController.class)
@ControllerTest
class ClaimNoteControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ClaimNoteService claimNoteService;

    @Test
    void notesAreReturned() throws Exception {
        when(claimNoteService.getNotes(3)).thenReturn(List.of(note()));

        mockMvc.perform(get("/api/v1/claims/3/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].noteText").value("Called Ben"))
                .andExpect(jsonPath("$[0].createdByName").value("Mei Tan"));
    }

    @Test
    void addedNoteIsReturned() throws Exception {
        when(claimNoteService.addNote(3, new NoteRequestDto("Called Ben"))).thenReturn(note());

        mockMvc.perform(post("/api/v1/claims/3/notes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"noteText\": \"Called Ben\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void emptyAndTooLongNotesAreRefused() throws Exception {
        for (String text : List.of(" ", "x".repeat(4001))) {
            mockMvc.perform(post("/api/v1/claims/3/notes").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"noteText\": \"%s\"}".formatted(text)))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(claimNoteService);
    }

    @Test
    void notesOfAnUnknownClaimAreNotFound() throws Exception {
        when(claimNoteService.getNotes(99)).thenThrow(new NotFoundException("Claim 99 not found"));

        mockMvc.perform(get("/api/v1/claims/99/notes")).andExpect(status().isNotFound());
    }

    @Test
    @WithAnonymousUser
    void loginIsRequired() throws Exception {
        mockMvc.perform(get("/api/v1/claims/3/notes")).andExpect(status().isUnauthorized());
        verifyNoInteractions(claimNoteService);
    }

    private NoteDto note() {
        return NoteDto.builder().id(7).noteText("Called Ben").createdByName("Mei Tan").build();
    }
}
