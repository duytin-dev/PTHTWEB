package com.ntt.service;

import com.ntt.pojo.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {
    User getUserByUsername(String username);

    User register(String username, String email, String password, String firstName, String lastName, String role);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean authenticate(String username, String password);
}
