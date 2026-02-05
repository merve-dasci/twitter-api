package com.merve.twitter.controller;

import com.merve.twitter.dto.request.TweetPatchRequestDto;
import com.merve.twitter.dto.request.TweetRequestDto;
import com.merve.twitter.dto.response.TweetResponseDto;
import com.merve.twitter.service.TweetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/tweet")
public class TweetController {

    private final TweetService tweetService;

    public TweetController(TweetService tweetService) {
        this.tweetService = tweetService;
    }

    @GetMapping
    public List<TweetResponseDto> findAll() {
        return tweetService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TweetResponseDto create(@Valid @RequestBody TweetRequestDto tweetRequestDto,
                                   Principal principal) {
        return tweetService.create(tweetRequestDto, principal.getName());
    }


    @GetMapping("/findByUserId")
    public List<TweetResponseDto> findByUserId(@RequestParam("userId") Long userId) {
        return tweetService.findByUserId(userId);
    }

    @GetMapping("/findById")
    public TweetResponseDto findById(@RequestParam("id") Long id) {
        return tweetService.findById(id);
    }

    @PutMapping("/{id}")
    public TweetResponseDto update(@PathVariable("id") Long id,
                                   @Valid @RequestBody TweetPatchRequestDto tweetPatchRequestDto,
                                   Principal principal) {
        return tweetService.update(id, principal.getName(), tweetPatchRequestDto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id,
                       Principal principal) {
        tweetService.delete(id, principal.getName());
    }
}
