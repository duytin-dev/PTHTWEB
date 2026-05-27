package com.ntt.repository.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ntt.pojo.Transaction;
import com.ntt.pojo.TransactionDetail;
import com.ntt.repository.TransactionRepository;

@Repository
@Transactional
public class TransactionRepositoryImpl implements TransactionRepository {

    @Autowired
    private LocalSessionFactoryBean factory;

    @Override
    public Optional<Transaction> findByOrderId(String orderId) {
        Session session = factory.getObject().getCurrentSession();
        UUID uuid = parseOrderUuid(orderId);
        Transaction tx = session.get(Transaction.class, uuid);
        if (tx != null) {
            return Optional.of(tx);
        }
        List<Transaction> byCode = session.createQuery(
                        "SELECT t FROM Transaction t WHERE t.orderCode = :orderCode", Transaction.class)
                .setParameter("orderCode", orderId)
                .setMaxResults(1)
                .getResultList();
        return byCode.isEmpty() ? Optional.empty() : Optional.of(byCode.get(0));
    }

    private static UUID parseOrderUuid(String orderId) {
        try {
            return UUID.fromString(orderId);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("orderId không hợp lệ (cần định dạng UUID)", ex);
        }
    }

    @Override
    public Transaction save(Transaction transaction) {
        Session session = factory.getObject().getCurrentSession();
        session.persist(transaction);
        session.flush();
        return transaction;
    }

    @Override
    public Transaction update(Transaction transaction) {
        Session session = factory.getObject().getCurrentSession();
        Transaction merged = session.merge(transaction);
        session.flush();
        return merged;
    }

    @Override
    public TransactionDetail saveDetail(TransactionDetail detail) {
        Session session = factory.getObject().getCurrentSession();
        session.persist(detail);
        session.flush();
        return detail;
    }

    @Override
    public Optional<TransactionDetail> findDetailByOrderId(String orderId) {
        Session session = factory.getObject().getCurrentSession();
        List<TransactionDetail> list = session.createQuery(
                        "SELECT d FROM TransactionDetail d WHERE d.transactionId.id = :orderId",
                        TransactionDetail.class)
                .setParameter("orderId", parseOrderUuid(orderId))
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
