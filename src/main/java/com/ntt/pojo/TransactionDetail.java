package com.ntt.pojo;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "transaction_detail")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@ToString(of = "id")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@NamedQueries({
    @NamedQuery(name = "TransactionDetail.findAll", query = "SELECT t FROM TransactionDetail t"),
    @NamedQuery(name = "TransactionDetail.findById", query = "SELECT t FROM TransactionDetail t WHERE t.id = :id"),
    @NamedQuery(
            name = "TransactionDetail.findByTransactionId",
            query = "SELECT t FROM TransactionDetail t WHERE t.transactionId = :transactionId"),
    @NamedQuery(
            name = "TransactionDetail.findByCourseId",
            query = "SELECT t FROM TransactionDetail t WHERE t.courseId = :courseId"),
    @NamedQuery(
            name = "TransactionDetail.findByPriceAtPurchase",
            query = "SELECT t FROM TransactionDetail t WHERE t.priceAtPurchase = :priceAtPurchase"),
    @NamedQuery(
            name = "TransactionDetail.findByActive",
            query = "SELECT t FROM TransactionDetail t WHERE t.active = :active")
})
public class TransactionDetail extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    Long id;

    @JoinColumn(name = "transaction_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    Transaction transactionId;

    @JoinColumn(name = "course_id", referencedColumnName = "id")
    @ManyToOne
    Course courseId;

    @Basic(optional = false)
    @Column(name = "price_at_purchase")
    BigDecimal priceAtPurchase;
}
