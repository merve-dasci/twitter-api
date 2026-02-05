package com.merve.twitter.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
@Entity
@Table(name = "retweets", schema = "twitter", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "tweet_id"})
)
public class Retweet extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;
    @ManyToOne
    @JoinColumn(name = "tweet_id", nullable = false)
    @ToString.Exclude
    private Tweet tweet;
}
