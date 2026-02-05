package com.merve.twitter.controller;

import com.merve.twitter.dto.request.RetweetRequestDto;
import com.merve.twitter.dto.response.RetweetResponseDto;
import com.merve.twitter.service.RetweetService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;


@RestController
public class RetweetController {

    private final RetweetService retweetService;

    public RetweetController(RetweetService retweetService){
        this.retweetService = retweetService;
    }

    @PostMapping("/retweet")
    public RetweetResponseDto retweet(@Valid @RequestBody RetweetRequestDto dto,
                                      Principal principal){
        return retweetService.retweet(dto, principal.getName());
    }

    @DeleteMapping("/retweet/{id}")
    public void delete(@PathVariable("id") Long id,
                       Principal principal){
        retweetService.delete(id, principal.getName());
    }

    @GetMapping("/retweet/find")
    public RetweetResponseDto find(@RequestParam("tweetId") Long tweetId,
                                   Principal principal){
        return retweetService.findByUserAndTweet(principal.getName(), tweetId);
    }
}