package com.ntt.repository;

import com.ntt.pojo.User;

public interface UserRepository {
    User getUserByUsername(String username);

    User getUserByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    User getUserById(Long id);

    User addUser(User u);

    User updateUser(User u);

    boolean authenticate(String username, String password);
}
