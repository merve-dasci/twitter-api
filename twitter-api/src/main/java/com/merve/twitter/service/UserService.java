package com.merve.twitter.service;

import com.merve.twitter.entity.User;

import java.util.List;

public interface UserService {
    User findById(Long id);

    User findByEmail(String email);

    List<User> findAll();

    User create(User user);

    void delete(Long id);
}
