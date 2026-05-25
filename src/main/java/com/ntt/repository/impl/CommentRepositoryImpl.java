package com.ntt.repository.impl;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.pojo.Comment;
import com.ntt.repository.CommentRepository;

@Repository
@Transactional
public class CommentRepositoryImpl implements CommentRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public Optional<Comment> findById(Long id) {
        Session session = factory.getObject().getCurrentSession();
        Comment comment = session.get(Comment.class, id);
        return Optional.ofNullable(comment);
    }

    @Override
    public long countByLessonId(Long lessonId) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT COUNT(c) FROM Comment c WHERE c.lessonId.id = :lessonId AND c.active = true",
                        Long.class)
                .setParameter("lessonId", lessonId)
                .getSingleResult();
    }

    @Override
    public List<Comment> findByLessonId(Long lessonId, int page, int size) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT c FROM Comment c "
                                + "JOIN FETCH c.userId "
                                + "JOIN FETCH c.lessonId l "
                                + "JOIN FETCH l.courseId "
                                + "WHERE c.lessonId.id = :lessonId AND c.active = true "
                                + "ORDER BY c.createdDate DESC",
                        Comment.class)
                .setParameter("lessonId", lessonId)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public long countByCourseId(Long courseId) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT COUNT(c) FROM Comment c WHERE c.lessonId.courseId.id = :courseId AND c.active = true",
                        Long.class)
                .setParameter("courseId", courseId)
                .getSingleResult();
    }

    @Override
    public List<Comment> findByCourseId(Long courseId, int page, int size) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT c FROM Comment c "
                                + "JOIN FETCH c.userId "
                                + "JOIN FETCH c.lessonId l "
                                + "JOIN FETCH l.courseId "
                                + "WHERE l.courseId.id = :courseId AND c.active = true "
                                + "ORDER BY c.createdDate DESC",
                        Comment.class)
                .setParameter("courseId", courseId)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public Comment save(Comment comment) {
        Session session = factory.getObject().getCurrentSession();
        session.persist(comment);
        session.flush();
        return comment;
    }

    @Override
    public void delete(Comment comment) {
        Session session = factory.getObject().getCurrentSession();
        session.remove(session.contains(comment) ? comment : session.merge(comment));
        session.flush();
    }
}
