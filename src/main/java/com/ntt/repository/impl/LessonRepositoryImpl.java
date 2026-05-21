package com.ntt.repository.impl;

import java.util.List;

import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.pojo.Lesson;
import com.ntt.repository.LessonRepository;

@Repository
@Transactional
public class LessonRepositoryImpl implements LessonRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public Lesson findById(Long id) {
        Session session = factory.getObject().getCurrentSession();
        return session.get(Lesson.class, id);
    }

    @Override
    public List<Lesson> findByCourseId(Long courseId) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT l FROM Lesson l WHERE l.courseId.id = :courseId ORDER BY l.lessonOrder ASC",
                        Lesson.class)
                .setParameter("courseId", courseId)
                .getResultList();
    }

    @Override
    public Lesson save(Lesson lesson) {
        Session session = factory.getObject().getCurrentSession();
        session.persist(lesson);
        session.flush();
        return lesson;
    }

    @Override
    public Lesson update(Lesson lesson) {
        Session session = factory.getObject().getCurrentSession();
        Lesson merged = session.merge(lesson);
        session.flush();
        return merged;
    }

    @Override
    public void delete(Lesson lesson) {
        Session session = factory.getObject().getCurrentSession();
        session.remove(session.contains(lesson) ? lesson : session.merge(lesson));
        session.flush();
    }
}
