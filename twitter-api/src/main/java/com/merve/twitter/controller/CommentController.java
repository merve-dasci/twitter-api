package com.merve.twitter.controller;

import com.merve.twitter.dto.request.CommentPatchRequestDto;
import com.merve.twitter.dto.request.CommentRequestDto;
import com.merve.twitter.dto.response.CommentResponseDto;
import com.merve.twitter.entity.Comment;
import com.merve.twitter.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/comment")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public CommentResponseDto create(@Valid @RequestBody CommentRequestDto dto,
                                     Principal principal) {
        return commentService.create(dto, principal.getName());
    }

    @GetMapping("/findByTweetId")
    public List<CommentResponseDto> findByTweetId(@RequestParam("tweetId") Long tweetId){
        return commentService.findByTweetId(tweetId);
    }

    @PutMapping("/{id}")
    public CommentResponseDto update(@PathVariable("id") Long id, @Valid @RequestBody CommentPatchRequestDto patch,
                                     Principal principal) {
        return commentService.update(id, principal.getName(), patch);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id, Principal principal) {
        commentService.delete(id, principal.getName());
    }
}