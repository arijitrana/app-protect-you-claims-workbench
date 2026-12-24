package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.MessageDto;
import com.protectyou.claimsworkbench.dto.MessageRequestDto;
import com.protectyou.claimsworkbench.dto.RepairerDto;
import com.protectyou.claimsworkbench.enums.MessageStatus;
import com.protectyou.claimsworkbench.exception.CustomException;
import com.protectyou.claimsworkbench.service.RepairerMessageService;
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

@WebMvcTest(RepairerMessageController.class)
@ControllerTest
class RepairerMessageControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private RepairerMessageService repairerMessageService;

    @Test
    void repairersAreReturned() throws Exception {
        when(repairerMessageService.getRepairers(3))
                .thenReturn(List.of(RepairerDto.builder().id(1).name("City Auto Garage").build()));

        mockMvc.perform(get("/api/v1/claims/3/repairers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("City Auto Garage"));
    }

    @Test
    void messagesAreReturned() throws Exception {
        when(repairerMessageService.getMessages(3)).thenReturn(List.of(message(MessageStatus.FAILED)));

        mockMvc.perform(get("/api/v1/claims/3/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("FAILED"));
    }

    @Test
    void addedMessageIsReturnedAsPending() throws Exception {
        when(repairerMessageService.addMessage(3, new MessageRequestDto(1L, "Please quote")))
                .thenReturn(message(MessageStatus.PENDING));

        mockMvc.perform(post("/api/v1/claims/3/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"repairerId": 1, "messageText": "Please quote"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void messageNeedsARepairerAndText() throws Exception {
        mockMvc.perform(post("/api/v1/claims/3/messages").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message.length()").value(2));
        verifyNoInteractions(repairerMessageService);
    }

    @Test
    void failedMessageCanBeRetried() throws Exception {
        when(repairerMessageService.retryMessage(3, 7)).thenReturn(message(MessageStatus.PENDING));

        mockMvc.perform(post("/api/v1/claims/3/messages/7/retry"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void sentMessageCannotBeRetried() throws Exception {
        when(repairerMessageService.retryMessage(3, 7)).thenThrow(new CustomException("Only a failed message"));

        mockMvc.perform(post("/api/v1/claims/3/messages/7/retry")).andExpect(status().isBadRequest());
    }

    @Test
    @WithAnonymousUser
    void loginIsRequired() throws Exception {
        mockMvc.perform(get("/api/v1/claims/3/messages")).andExpect(status().isUnauthorized());
        verifyNoInteractions(repairerMessageService);
    }

    private MessageDto message(MessageStatus status) {
        return MessageDto.builder().id(7).repairerName("City Auto Garage").messageText("Please quote")
                .status(status).build();
    }
}
