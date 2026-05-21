package com.ntt.repository.impl;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.pojo.ManageCourse;
import com.ntt.repository.ManageCourseRepository;

@Repository
@Transactional
public class ManageCourseRepositoryImpl implements ManageCourseRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public Optional<ManageCourse> findByStudentAndCourse(Long studentId, Long courseId) {
        Session session = factory.getObject().getCurrentSession();
        List<ManageCourse> list = session.createQuery(
                        "SELECT m FROM ManageCourse m "
                                + "JOIN FETCH m.courseId "
                                + "JOIN FETCH m.studentId "
                                + "WHERE m.studentId.id = :studentId AND m.courseId.id = :courseId",
                        ManageCourse.class)
                .setParameter("studentId", studentId)
                .setParameter("courseId", courseId)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public Optional<ManageCourse> findActiveEnrollment(Long studentId, Long courseId, String status) {
        Session session = factory.getObject().getCurrentSession();
        List<ManageCourse> list = session.createQuery(
                        "SELECT m FROM ManageCourse m "
                                + "JOIN FETCH m.courseId "
                                + "JOIN FETCH m.studentId "
                                + "WHERE m.studentId.id = :studentId AND m.courseId.id = :courseId AND m.status = :status",
                        ManageCourse.class)
                .setParameter("studentId", studentId)
                .setParameter("courseId", courseId)
                .setParameter("status", status)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public List<ManageCourse> findByStudentIdAndStatus(Long studentId, String status) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT m FROM ManageCourse m "
                                + "JOIN FETCH m.courseId c "
                                + "JOIN FETCH c.instructorId "
                                + "JOIN FETCH c.categoryId "
                                + "WHERE m.studentId.id = :studentId AND m.status = :status "
                                + "ORDER BY m.createdDate DESC",
                        ManageCourse.class)
                .setParameter("studentId", studentId)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public List<ManageCourse> findByCourseIdAndStatus(Long courseId, String status) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT m FROM ManageCourse m "
                                + "JOIN FETCH m.studentId "
                                + "WHERE m.courseId.id = :courseId AND m.status = :status "
                                + "ORDER BY m.createdDate DESC",
                        ManageCourse.class)
                .setParameter("courseId", courseId)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public ManageCourse save(ManageCourse enrollment) {
        Session session = factory.getObject().getCurrentSession();
        session.persist(enrollment);
        session.flush();
        return enrollment;
    }

    @Override
    public ManageCourse update(ManageCourse enrollment) {
        Session session = factory.getObject().getCurrentSession();
        ManageCourse merged = session.merge(enrollment);
        session.flush();
        return merged;
    }
}
