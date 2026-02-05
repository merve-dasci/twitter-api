package com.merve.twitter.repository;

import com.merve.twitter.entity.Tweet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TweetRepository extends JpaRepository<Tweet, Long> {
    List<Tweet> findByUser_IdOrderByCreatedAtDesc(Long userId);
    List<Tweet> findAllByOrderByCreatedAtDesc();
}

