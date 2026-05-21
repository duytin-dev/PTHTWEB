package com.ntt.repository.impl;

import jakarta.persistence.NoResultException;
import jakarta.persistence.Query;

import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.pojo.User;
import com.ntt.repository.UserRepository;

@Repository
@Transactional
public class UserRepositoryImpl implements UserRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public User getUserByUsername(String username) {
        try {
            Session session = this.factory.getObject().getCurrentSession();
            Query q = session.createNamedQuery("User.findByUsername", User.class);
            q.setParameter("username", username);
            return (User) q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public User getUserByEmail(String email) {
        try {
            Session session = this.factory.getObject().getCurrentSession();
            Query q = session.createNamedQuery("User.findByEmail", User.class);
            q.setParameter("email", email);
            return (User) q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return getUserByUsername(username) != null;
    }

    @Override
    public boolean existsByEmail(String email) {
        return getUserByEmail(email) != null;
    }

    @Override
    public User getUserById(Long id) {
        Session session = this.factory.getObject().getCurrentSession();
        return session.get(User.class, id);
    }

    @Override
    public User addUser(User u) {
        Session session = this.factory.getObject().getCurrentSession();
        session.persist(u);
        // Force SQL execution here so DB constraint errors are thrown in-service/controller flow.
        session.flush();

        return u;
    }

    @Override
    public User updateUser(User u) {
        Session session = this.factory.getObject().getCurrentSession();
        User merged = session.merge(u);
        session.flush();
        return merged;
    }

    @Override
    public boolean authenticate(String username, String password) {
        User u = this.getUserByUsername(username);
        if (u == null || u.getPassword() == null) {
            return false;
        }
        return this.passwordEncoder.matches(password, u.getPassword());
    }
}
