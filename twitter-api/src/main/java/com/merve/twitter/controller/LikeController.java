package com.merve.twitter.controller;

import com.merve.twitter.dto.request.LikeRequestDto;
import com.merve.twitter.service.LikeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping("/like")
    public long like(@Valid @RequestBody LikeRequestDto dto, Principal principal){
        likeService.like(dto, principal.getName());
        return likeService.countByTweetId(dto.tweetId());
    }

    @PostMapping("/dislike")
    public long dislike(@Valid @RequestBody LikeRequestDto dto, Principal principal){
        likeService.dislike(dto, principal.getName());
        return likeService.countByTweetId(dto.tweetId());
    }
}