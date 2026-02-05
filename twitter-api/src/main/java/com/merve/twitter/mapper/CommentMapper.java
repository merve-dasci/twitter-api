package com.merve.twitter.mapper;

import com.merve.twitter.dto.request.CommentPatchRequestDto;
import com.merve.twitter.dto.request.CommentRequestDto;
import com.merve.twitter.dto.response.CommentResponseDto;
import com.merve.twitter.entity.Comment;
import com.merve.twitter.entity.Tweet;
import com.merve.twitter.entity.User;

import org.springframework.stereotype.Component;

@Component
public class CommentMapper {
    public Comment toEntity(CommentRequestDto commentRequestDto, User user, Tweet tweet){
        Comment comment = new Comment();
        comment.setContent(commentRequestDto.content());
        comment.setUser(user);
        comment.setTweet(tweet);
        return comment;
    }
    public CommentResponseDto toResponseDto(Comment comment){
        return new CommentResponseDto(comment.getId(), comment.getContent(), comment.getUser().getId(), comment.getUser().getUsername(), comment.getTweet().getId(), comment.getCreatedAt(), comment.getUpdatedAt());
    }
    public void updateEntity(Comment commentToUpdate, CommentPatchRequestDto commentPatchRequestDto){
        if(commentPatchRequestDto.content() != null)
            commentToUpdate.setContent(commentPatchRequestDto.content());
    }
}
