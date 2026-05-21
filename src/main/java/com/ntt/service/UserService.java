package com.ntt.service;

import org.springframework.security.core.userdetails.UserDetailsService;

import com.ntt.pojo.User;

public interface UserService extends UserDetailsService {

    User getUserById(Long id);

    User getUserByUsername(String username);

    User register(User user);

    User verifyInstructor(Long instructorId, Long adminId);

    void validateLoginAllowed(User user);

    void requireVerifiedInstructor(User user);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean authenticate(String username, String password);
}
