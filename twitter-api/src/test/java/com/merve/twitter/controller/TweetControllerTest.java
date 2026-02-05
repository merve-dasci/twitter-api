package com.merve.twitter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.merve.twitter.dto.request.TweetPatchRequestDto;
import com.merve.twitter.dto.request.TweetRequestDto;
import com.merve.twitter.dto.response.TweetResponseDto;
import com.merve.twitter.service.TweetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TweetController.class)
@AutoConfigureMockMvc(addFilters = false)
class TweetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TweetService tweetService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createTweetSuccess() throws Exception {
        TweetRequestDto req = new TweetRequestDto("ilk tweetim");

        TweetResponseDto res = new TweetResponseDto(
                10L, "ilk tweetim", 1L, "merve", null, null
        );

        when(tweetService.create(any(TweetRequestDto.class), anyString())).thenReturn(res);

        mockMvc.perform(post("/tweet")
                        .principal(() -> "merve@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.content").value("ilk tweetim"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.username").value("merve"));
    }


    @Test
    void updateTweetSuccess() throws Exception {
        TweetPatchRequestDto patch = new TweetPatchRequestDto("yeni icerik");

        TweetResponseDto updated = new TweetResponseDto(
                5L, "yeni icerik", 1L, "merve", null, null
        );

        when(tweetService.update(eq(5L), eq("merve@test.com"), any(TweetPatchRequestDto.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/tweet/5")
                        .principal(() -> "merve@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.content").value("yeni icerik"));

    }
}
