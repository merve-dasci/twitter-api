package com.merve.twitter.service;

import com.merve.twitter.dto.request.CommentPatchRequestDto;
import com.merve.twitter.dto.request.CommentRequestDto;
import com.merve.twitter.dto.response.CommentResponseDto;
import com.merve.twitter.entity.Comment;
import com.merve.twitter.entity.Tweet;
import com.merve.twitter.entity.User;
import com.merve.twitter.exception.CommentException;
import com.merve.twitter.exception.TweetException;
import com.merve.twitter.exception.UserException;
import com.merve.twitter.mapper.CommentMapper;
import com.merve.twitter.repository.CommentRepository;
import com.merve.twitter.repository.TweetRepository;
import com.merve.twitter.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final TweetRepository tweetRepository;
    private final CommentMapper commentMapper;

    private User getCurrentUser(String principalName) {
        return userRepository.findByEmail(principalName)
                .orElseThrow(() -> new UserException("User bulunamadı", HttpStatus.NOT_FOUND));
    }

    @Override
    public CommentResponseDto create(CommentRequestDto dto, String principalName) {

        User currentUser = getCurrentUser(principalName);

        Tweet tweet = tweetRepository.findById(dto.tweetId())
                .orElseThrow(() -> new TweetException("Tweet bulunamadı", HttpStatus.NOT_FOUND));


        Comment comment = commentMapper.toEntity(dto, currentUser, tweet);

        comment = commentRepository.save(comment);

        return commentMapper.toResponseDto(comment);
    }

    @Override
    public CommentResponseDto update(Long commentId, String principalName, CommentPatchRequestDto patch) {

        Comment commentToUpdate = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentException("Comment bulunamadı", HttpStatus.NOT_FOUND));

        User currentUser = getCurrentUser(principalName);

        if (!commentToUpdate.getUser().getId().equals(currentUser.getId())) {
            throw new CommentException("Sadece yorum sahibi güncelleyebilir.", HttpStatus.FORBIDDEN);
        }

        commentMapper.updateEntity(commentToUpdate, patch);
        commentRepository.save(commentToUpdate);

        return commentMapper.toResponseDto(commentToUpdate);
    }

    @Override
    public List<CommentResponseDto> findByTweetId(Long tweetId) {
        return commentRepository.findByTweet_Id(tweetId)
                .stream()
                .map(commentMapper::toResponseDto)
                .toList();
    }

    @Override
    public void delete(Long commentId, String principalName) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentException("Comment bulunamadı", HttpStatus.NOT_FOUND));

        User currentUser = getCurrentUser(principalName);

        Long commentOwnerId = comment.getUser().getId();
        Long tweetOwnerId = comment.getTweet().getUser().getId();


        if (!currentUser.getId().equals(commentOwnerId) && !currentUser.getId().equals(tweetOwnerId)) {
            throw new CommentException("Sadece yorum sahibi veya tweet sahibi silebilir.", HttpStatus.FORBIDDEN);
        }

        commentRepository.delete(comment);
    }
}
