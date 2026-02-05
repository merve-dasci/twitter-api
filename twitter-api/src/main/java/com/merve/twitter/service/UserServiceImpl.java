package com.merve.twitter.service;

import com.merve.twitter.entity.User;
import com.merve.twitter.exception.UserException;
import com.merve.twitter.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {


    private final UserRepository userRepository;

    @Override
    public User findById(Long id) {
        return userRepository
                .findById(id)
                .orElseThrow(() ->
                        new UserException("User bulunamadı, id : " + id, HttpStatus.NOT_FOUND)
                );
    }

    @Override
    public User findByEmail(String email) {
        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new UserException("User bulunamadı, email : " + email, HttpStatus.NOT_FOUND)
                );
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User create(User user) {
        return userRepository.save(user);
    }

    @Override
    public void delete(Long id) {
        User user = findById(id);
        userRepository.delete(user);
    }
}
