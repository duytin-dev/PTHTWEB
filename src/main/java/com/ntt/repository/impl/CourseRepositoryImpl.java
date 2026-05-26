package com.ntt.repository.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.pojo.Course;
import com.ntt.repository.CourseRepository;
import com.ntt.repository.CourseSearchCriteria;

@Repository
@Transactional
public class CourseRepositoryImpl implements CourseRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public Course findById(Long id) {
        Session session = factory.getObject().getCurrentSession();
        return session.get(Course.class, id);
    }

    @Override
    public Course findByIdWithDetails(Long id) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT c FROM Course c "
                                + "JOIN FETCH c.instructorId "
                                + "JOIN FETCH c.categoryId "
                                + "WHERE c.id = :id",
                        Course.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    @Override
    public List<Course> findByInstructorId(Long instructorId) {
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT c FROM Course c JOIN FETCH c.categoryId WHERE c.instructorId.id = :instructorId",
                        Course.class)
                .setParameter("instructorId", instructorId)
                .getResultList();
    }

    @Override
    public Course save(Course course) {
        Session session = factory.getObject().getCurrentSession();
        session.persist(course);
        session.flush();
        return course;
    }

    @Override
    public Course update(Course course) {
        Session session = factory.getObject().getCurrentSession();
        Course merged = session.merge(course);
        session.flush();
        return merged;
    }

    @Override
    public void delete(Course course) {
        Session session = factory.getObject().getCurrentSession();
        session.remove(session.contains(course) ? course : session.merge(course));
        session.flush();
    }

    @Override
    public long countSearch(CourseSearchCriteria criteria) {
        QueryParts parts = buildSearchQuery(criteria, true);
        Session session = factory.getObject().getCurrentSession();
        var query = session.createQuery(parts.hql(), Long.class);
        parts.params().forEach(query::setParameter);
        return query.uniqueResult();
    }

    @Override
    public List<Course> search(CourseSearchCriteria criteria) {
        QueryParts parts = buildSearchQuery(criteria, false);
        Session session = factory.getObject().getCurrentSession();
        var query = session.createQuery(parts.hql(), Course.class);
        parts.params().forEach(query::setParameter);
        query.setFirstResult(criteria.getPage() * criteria.getSize());
        query.setMaxResults(criteria.getSize());
        return query.getResultList();
    }

    private QueryParts buildSearchQuery(CourseSearchCriteria criteria, boolean count) {
        StringBuilder hql = new StringBuilder(
                count
                        ? "SELECT COUNT(c) FROM Course c JOIN c.instructorId i WHERE 1=1"
                        : "SELECT c FROM Course c JOIN FETCH c.instructorId i JOIN FETCH c.categoryId WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (Boolean.TRUE.equals(criteria.getActiveOnly())) {
            hql.append(" AND c.active = true");
        }
        if (criteria.getKeyword() != null && !criteria.getKeyword().isBlank()) {
            hql.append(" AND (LOWER(c.subject) LIKE :keyword OR LOWER(c.description) LIKE :keyword)");
            params.put("keyword", "%" + criteria.getKeyword().trim().toLowerCase() + "%");
        }
        if (criteria.getInstructorUsername() != null
                && !criteria.getInstructorUsername().isBlank()) {
            hql.append(" AND LOWER(i.username) = :instructorUsername");
            params.put(
                    "instructorUsername",
                    criteria.getInstructorUsername().trim().toLowerCase());
        }
        if (criteria.getCategoryId() != null) {
            hql.append(" AND c.categoryId.id = :categoryId");
            params.put("categoryId", criteria.getCategoryId());
        }
        if (criteria.getMinPrice() != null) {
            hql.append(" AND c.price >= :minPrice");
            params.put("minPrice", criteria.getMinPrice());
        }
        if (criteria.getMaxPrice() != null) {
            hql.append(" AND c.price <= :maxPrice");
            params.put("maxPrice", criteria.getMaxPrice());
        }

        if (!count) {
            String sortBy = "subject".equalsIgnoreCase(criteria.getSortBy()) ? "c.subject" : "c.price";
            String sortDir = "desc".equalsIgnoreCase(criteria.getSortDir()) ? "DESC" : "ASC";
            hql.append(" ORDER BY ").append(sortBy).append(" ").append(sortDir);
        }

        return new QueryParts(hql.toString(), params);
    }

    @Override
    public List<Course> findActiveForCompare(Long categoryId, String keyword, int limit) {
        StringBuilder hql =
                new StringBuilder("SELECT c FROM Course c JOIN FETCH c.instructorId i JOIN FETCH c.categoryId cat "
                        + "WHERE c.active = true AND c.categoryId.id = :categoryId");
        Map<String, Object> params = new HashMap<>();
        params.put("categoryId", categoryId);
        if (keyword != null && !keyword.isBlank()) {
            hql.append(" AND (LOWER(c.subject) LIKE :keyword OR LOWER(c.description) LIKE :keyword)");
            params.put("keyword", "%" + keyword.trim().toLowerCase() + "%");
        }
        hql.append(" ORDER BY c.price ASC, c.duration ASC");
        Session session = factory.getObject().getCurrentSession();
        var query = session.createQuery(hql.toString(), Course.class);
        params.forEach(query::setParameter);
        query.setMaxResults(Math.max(limit, 2));
        return query.getResultList();
    }

    @Override
    public List<Course> findActiveByIds(List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) {
            return List.of();
        }
        Session session = factory.getObject().getCurrentSession();
        return session.createQuery(
                        "SELECT c FROM Course c "
                                + "JOIN FETCH c.instructorId "
                                + "JOIN FETCH c.categoryId "
                                + "WHERE c.id IN :ids AND c.active = true "
                                + "ORDER BY c.subject ASC",
                        Course.class)
                .setParameterList("ids", courseIds)
                .getResultList();
    }

    private record QueryParts(String hql, Map<String, Object> params) {}
}
