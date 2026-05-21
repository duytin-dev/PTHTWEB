package com.ntt.repository.impl;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.pojo.LessonProgress;
import com.ntt.repository.LessonProgressRepository;

@Repository
@Transactional
public class LessonProgressRepositoryImpl implements LessonProgressRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public Optional<LessonProgress> findByStudentAndLesson(Long studentId, Long lessonId) {
        Session session = factory.getObject().getCurrentSession();
        List<LessonProgress> list = session.createQuery(
                        "SELECT p FROM LessonProgress p "
                                + "JOIN FETCH p.lessonId "
                                + "WHERE p.studentId.id = :studentId AND p.lessonId.id = :lessonId",
                        LessonProgress.class)
                .setParameter("studentId", studentId)
                .setParameter("lessonId", lessonId)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public List<LessonProgress> findByStudentAndCourse(Long studentId, Long courseId) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT p FROM LessonProgress p "
                                + "JOIN FETCH p.lessonId l "
                                + "WHERE p.studentId.id = :studentId AND l.courseId.id = :courseId",
                        LessonProgress.class)
                .setParameter("studentId", studentId)
                .setParameter("courseId", courseId)
                .getResultList();
    }

    @Override
    public List<LessonProgress> findByCourseId(Long courseId) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT p FROM LessonProgress p "
                                + "JOIN FETCH p.lessonId l "
                                + "JOIN FETCH p.studentId "
                                + "WHERE l.courseId.id = :courseId",
                        LessonProgress.class)
                .setParameter("courseId", courseId)
                .getResultList();
    }

    @Override
    public LessonProgress save(LessonProgress progress) {
        Session session = factory.getObject().getCurrentSession();
        session.persist(progress);
        session.flush();
        return progress;
    }

    @Override
    public LessonProgress update(LessonProgress progress) {
        Session session = factory.getObject().getCurrentSession();
        LessonProgress merged = session.merge(progress);
        session.flush();
        return merged;
    }
}
