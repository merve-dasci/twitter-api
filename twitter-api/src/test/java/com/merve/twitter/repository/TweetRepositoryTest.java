package com.merve.twitter.repository;

import com.merve.twitter.entity.Tweet;
import com.merve.twitter.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TweetRepositoryTest {

    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;

    @Autowired
    public TweetRepositoryTest(TweetRepository tweetRepository, UserRepository userRepository) {
        this.tweetRepository = tweetRepository;
        this.userRepository = userRepository;
    }

    private User u;

    @BeforeEach
    void setUp() {
        String suffix = java.util.UUID.randomUUID().toString().substring(0, 8);

        u = new User();
        u.setUsername("mrv_" + suffix);
        u.setEmail("merve+" + suffix + "@test.com");
        u.setPassword("1234");
        u = userRepository.save(u);

        Tweet t1 = new Tweet();
        t1.setUser(u);
        t1.setContent("tweet1");

        Tweet t2 = new Tweet();
        t2.setUser(u);
        t2.setContent("tweet2");

        tweetRepository.saveAll(List.of(t1, t2));
    }

    @AfterEach
    void tearDown() {
        tweetRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void findByUserId_returnsUserTweets() {
        List<Tweet> result = tweetRepository.findByUser_IdOrderByCreatedAtDesc(u.getId());

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(t -> t.getUser().getId().equals(u.getId())));
    }
}

