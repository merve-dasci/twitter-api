package com.merve.twitter.repository;

import com.merve.twitter.entity.Retweet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface RetweetRepository extends JpaRepository<Retweet, Long> {
    Optional<Retweet> findByUser_IdAndTweet_Id(Long userId, Long tweetId);
}
