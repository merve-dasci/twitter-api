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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock private CommentRepository commentRepository;
    @Mock private TweetRepository tweetRepository;
    @Mock private UserRepository userRepository;
    @Mock private CommentMapper commentMapper;
    @InjectMocks
    private CommentServiceImpl commentService;

    private User user(Long id, String username, String email) {
        User u = new User();
        u.setId(id);
        u.setUsername(username);
        u.setEmail(email);
        return u;
    }

    private Tweet tweet(Long id, User owner) {
        Tweet t = new Tweet();
        t.setId(id);
        t.setUser(owner);
        t.setContent("tweet");
        return t;
    }

    private Comment comment(Long id, User u, Tweet t, String content) {
        Comment c = new Comment();
        c.setId(id);
        c.setUser(u);
        c.setTweet(t);
        c.setContent(content);
        return c;
    }

    @Test
    void createSuccess() {
        String principal = "merve@test.com";

        CommentRequestDto req = new CommentRequestDto(999L, 10L, "yorum"); // userId ignore
        User currentUser = user(1L, "merve", principal);
        Tweet tw = tweet(10L, currentUser);

        Comment entity = comment(null, currentUser, tw, "yorum");
        Comment saved = comment(99L, currentUser, tw, "yorum");

        CommentResponseDto resp = new CommentResponseDto(
                99L, "yorum", 1L, "merve", 10L,
                LocalDateTime.now(), null
        );

        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(currentUser));
        when(tweetRepository.findById(10L)).thenReturn(Optional.of(tw));
        when(commentMapper.toEntity(req, currentUser, tw)).thenReturn(entity);
        when(commentRepository.save(entity)).thenReturn(saved);
        when(commentMapper.toResponseDto(saved)).thenReturn(resp);

        CommentResponseDto result = commentService.create(req, principal);

        assertEquals(99L, result.id());
        assertEquals("yorum", result.content());
        assertEquals(1L, result.userId());
        assertEquals(10L, result.tweetId());

        verify(userRepository).findByEmail(principal);
        verify(tweetRepository).findById(10L);
        verify(commentRepository).save(entity);
        verify(commentMapper).toResponseDto(saved);
    }

    @Test
    void createUserNotFoundThrowsException() {
        String principal = "merve@test.com";
        CommentRequestDto req = new CommentRequestDto(1L, 10L, "x");

        when(userRepository.findByEmail(principal)).thenReturn(Optional.empty());

        UserException ex = assertThrows(UserException.class, () -> commentService.create(req, principal));
        assertEquals("User bulunamadı", ex.getMessage());

        verify(userRepository).findByEmail(principal);
        verifyNoInteractions(tweetRepository);
        verifyNoInteractions(commentRepository);
    }

    @Test
    void createTweetNotFoundThrowsException() {
        String principal = "merve@test.com";
        CommentRequestDto req = new CommentRequestDto(1L, 999L, "x");

        User currentUser = user(1L, "merve", principal);

        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(currentUser));
        when(tweetRepository.findById(999L)).thenReturn(Optional.empty());

        TweetException ex = assertThrows(TweetException.class, () -> commentService.create(req, principal));
        assertEquals("Tweet bulunamadı", ex.getMessage());

        verify(userRepository).findByEmail(principal);
        verify(tweetRepository).findById(999L);
        verifyNoInteractions(commentRepository);
    }

    @Test
    void updateNotOwnerThrowsForbidden() {
        String ownerPrincipal = "owner@test.com";
        String otherPrincipal = "other@test.com";

        User commentOwner = user(1L, "owner", ownerPrincipal);
        User other = user(2L, "other", otherPrincipal);

        Tweet tw = tweet(10L, commentOwner);
        Comment c = comment(50L, commentOwner, tw, "old");

        when(commentRepository.findById(50L)).thenReturn(Optional.of(c));
        when(userRepository.findByEmail(otherPrincipal)).thenReturn(Optional.of(other));

        CommentException ex = assertThrows(
                CommentException.class,
                () -> commentService.update(50L, otherPrincipal, new CommentPatchRequestDto("new"))
        );

        assertEquals("Sadece yorum sahibi güncelleyebilir.", ex.getMessage());

        verify(commentRepository).findById(50L);
        verify(userRepository).findByEmail(otherPrincipal);
        verify(commentMapper, never()).updateEntity(any(), any());
        verify(commentRepository, never()).save(any());
    }

    @Test
    void updateSuccess() {
        String principal = "merve@test.com";

        User commentOwner = user(1L, "merve", principal);
        Tweet tw = tweet(10L, commentOwner);
        Comment c = comment(50L, commentOwner, tw, "old");

        CommentPatchRequestDto patch = new CommentPatchRequestDto("new");

        CommentResponseDto resp = new CommentResponseDto(
                50L, "new", 1L, "merve", 10L,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(commentRepository.findById(50L)).thenReturn(Optional.of(c));
        when(userRepository.findByEmail(principal)).thenReturn(Optional.of(commentOwner));
        when(commentRepository.save(c)).thenReturn(c);
        when(commentMapper.toResponseDto(c)).thenReturn(resp);

        CommentResponseDto result = commentService.update(50L, principal, patch);

        assertEquals(50L, result.id());
        assertEquals("new", result.content());

        verify(commentRepository).findById(50L);
        verify(userRepository).findByEmail(principal);
        verify(commentMapper).updateEntity(c, patch);
        verify(commentRepository).save(c);
        verify(commentMapper).toResponseDto(c);
    }

    @Test
    void deleteByCommentOwnerSuccess() {
        String tweetOwnerPrincipal = "tweetOwner@test.com";
        String commentOwnerPrincipal = "commentOwner@test.com";

        User tweetOwner = user(1L, "tweetOwner", tweetOwnerPrincipal);
        User commentOwner = user(2L, "commentOwner", commentOwnerPrincipal);

        Tweet tw = tweet(10L, tweetOwner);
        Comment c = comment(50L, commentOwner, tw, "x");

        when(commentRepository.findById(50L)).thenReturn(Optional.of(c));
        when(userRepository.findByEmail(commentOwnerPrincipal)).thenReturn(Optional.of(commentOwner));

        commentService.delete(50L, commentOwnerPrincipal);

        verify(commentRepository).findById(50L);
        verify(userRepository).findByEmail(commentOwnerPrincipal);
        verify(commentRepository).delete(c);
    }

    @Test
    void deleteByTweetOwnerSuccess() {
        String tweetOwnerPrincipal = "tweetOwner@test.com";

        User tweetOwner = user(1L, "tweetOwner", tweetOwnerPrincipal);
        User commentOwner = user(2L, "commentOwner", "commentOwner@test.com");

        Tweet tw = tweet(10L, tweetOwner);
        Comment c = comment(50L, commentOwner, tw, "x");

        when(commentRepository.findById(50L)).thenReturn(Optional.of(c));
        when(userRepository.findByEmail(tweetOwnerPrincipal)).thenReturn(Optional.of(tweetOwner));

        commentService.delete(50L, tweetOwnerPrincipal);

        verify(commentRepository).findById(50L);
        verify(userRepository).findByEmail(tweetOwnerPrincipal);
        verify(commentRepository).delete(c);
    }

    @Test
    void deleteForbiddenThrowsException() {
        String strangerPrincipal = "stranger@test.com";

        User tweetOwner = user(1L, "tweetOwner", "tweetOwner@test.com");
        User commentOwner = user(2L, "commentOwner", "commentOwner@test.com");
        User stranger = user(3L, "stranger", strangerPrincipal);

        Tweet tw = tweet(10L, tweetOwner);
        Comment c = comment(50L, commentOwner, tw, "x");

        when(commentRepository.findById(50L)).thenReturn(Optional.of(c));
        when(userRepository.findByEmail(strangerPrincipal)).thenReturn(Optional.of(stranger));

        CommentException ex = assertThrows(CommentException.class, () -> commentService.delete(50L, strangerPrincipal));
        assertEquals("Sadece yorum sahibi veya tweet sahibi silebilir.", ex.getMessage());

        verify(commentRepository).findById(50L);
        verify(userRepository).findByEmail(strangerPrincipal);
        verify(commentRepository, never()).delete(any());
    }
}
