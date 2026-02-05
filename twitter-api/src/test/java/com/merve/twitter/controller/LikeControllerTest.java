package com.merve.twitter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.merve.twitter.dto.request.LikeRequestDto;
import com.merve.twitter.service.LikeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LikeController.class)
@AutoConfigureMockMvc(addFilters = false)
class LikeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LikeService likeService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void likeSuccess() throws Exception {
        LikeRequestDto dto = new LikeRequestDto(1L, 2L);

        doNothing().when(likeService).like(any(LikeRequestDto.class), eq("merve@test.com"));
        when(likeService.countByTweetId(2L)).thenReturn(1L);

        mockMvc.perform(post("/like")
                        .principal(() -> "merve@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void dislikeSuccess() throws Exception {
        LikeRequestDto dto = new LikeRequestDto(1L, 2L);

        doNothing().when(likeService).dislike(any(LikeRequestDto.class), eq("merve@test.com"));
        when(likeService.countByTweetId(2L)).thenReturn(0L);

        mockMvc.perform(post("/dislike")
                        .principal(() -> "merve@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }
}
