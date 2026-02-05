package com.merve.twitter.mapper;

import com.merve.twitter.dto.request.TweetPatchRequestDto;
import com.merve.twitter.dto.request.TweetRequestDto;
import com.merve.twitter.dto.response.TweetResponseDto;
import com.merve.twitter.entity.Tweet;
import com.merve.twitter.entity.User;
import org.springframework.stereotype.Component;

@Component
public class TweetMapper {
    public Tweet toEntity(TweetRequestDto tweetRequestDto, User user){
        Tweet tweet = new Tweet();
        tweet.setContent(tweetRequestDto.content());
        tweet.setUser(user);
        return tweet;
    }
    public TweetResponseDto toResponseDto(Tweet tweet){
       return new TweetResponseDto( tweet.getId(), tweet.getContent(), tweet.getUser().getId(), tweet.getUser().getUsername(), tweet.getCreatedAt(), tweet.getUpdatedAt());
    }
    public void updateEntity(Tweet tweetToUpdate, TweetPatchRequestDto tweetPatchRequestDto){
        if(tweetPatchRequestDto.content() != null)
            tweetToUpdate.setContent(tweetPatchRequestDto.content());
    }
}
