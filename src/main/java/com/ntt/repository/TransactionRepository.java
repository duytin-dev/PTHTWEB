package com.ntt.repository;

import java.util.Optional;

import com.ntt.pojo.Transaction;
import com.ntt.pojo.TransactionDetail;

public interface TransactionRepository {

    Optional<Transaction> findByOrderId(String orderId);

    Transaction save(Transaction transaction);

    Transaction update(Transaction transaction);

    TransactionDetail saveDetail(TransactionDetail detail);

    Optional<TransactionDetail> findDetailByOrderId(String orderId);
}
