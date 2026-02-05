package com.merve.twitter.mapper;

import com.merve.twitter.dto.request.LikeRequestDto;
import com.merve.twitter.entity.Like;
import com.merve.twitter.entity.Tweet;
import com.merve.twitter.entity.User;
import org.springframework.stereotype.Component;

@Component
public class LikeMapper {
    public Like toEntity(LikeRequestDto likeRequestDto, User user, Tweet tweet){
        Like like = new Like();
        like.setUser(user);
        like.setTweet(tweet);
        return like;
    }
}
