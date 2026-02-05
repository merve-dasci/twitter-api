package com.merve.twitter.mapper;

import com.merve.twitter.dto.request.RetweetRequestDto;
import com.merve.twitter.dto.response.RetweetResponseDto;
import com.merve.twitter.entity.Retweet;
import com.merve.twitter.entity.Tweet;
import com.merve.twitter.entity.User;
import org.springframework.stereotype.Component;

@Component
public class RetweetMapper {
    public Retweet toEntity(RetweetRequestDto dto, User user, Tweet tweet){
        Retweet r = new Retweet();
        r.setUser(user);
        r.setTweet(tweet);
        return r;
    }

    public RetweetResponseDto toResponseDto(Retweet retweet){
        return new RetweetResponseDto(retweet.getId(), retweet.getUser().getId(), retweet.getUser().getUsername(), retweet.getTweet().getId(), retweet.getCreatedAt());
    }
}
