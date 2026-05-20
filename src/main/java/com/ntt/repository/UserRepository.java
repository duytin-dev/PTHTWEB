package com.ntt.repository;

import com.ntt.pojo.User;

public interface UserRepository {
    User getUserByUsername(String username);

    User addUser(User u);

    boolean authenticate(String username, String password);
}
