package com.ntt.pojo;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "transaction")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@ToString(of = "id")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@NamedQueries({
    @NamedQuery(name = "Transaction.findAll", query = "SELECT t FROM Transaction t"),
    @NamedQuery(name = "Transaction.findById", query = "SELECT t FROM Transaction t WHERE t.id = :id"),
    @NamedQuery(name = "Transaction.findByUserId", query = "SELECT t FROM Transaction t WHERE t.userId = :userId"),
    @NamedQuery(
            name = "Transaction.findByOrderCode",
            query = "SELECT t FROM Transaction t WHERE t.orderCode = :orderCode"),
    @NamedQuery(
            name = "Transaction.findByTotalAmount",
            query = "SELECT t FROM Transaction t WHERE t.totalAmount = :totalAmount"),
    @NamedQuery(
            name = "Transaction.findByCurrency",
            query = "SELECT t FROM Transaction t WHERE t.currency = :currency"),
    @NamedQuery(name = "Transaction.findByStatus", query = "SELECT t FROM Transaction t WHERE t.status = :status"),
    @NamedQuery(
            name = "Transaction.findByProvider",
            query = "SELECT t FROM Transaction t WHERE t.provider = :provider"),
    @NamedQuery(
            name = "Transaction.findByProviderTransactionId",
            query = "SELECT t FROM Transaction t WHERE t.providerTransactionId = :providerTransactionId"),
    @NamedQuery(name = "Transaction.findByActive", query = "SELECT t FROM Transaction t WHERE t.active = :active")
})
public class Transaction extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.UUID)
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    private User userId;

    @Column(name = "order_code")
    String orderCode;

    @Basic(optional = false)
    @Column(name = "total_amount")
    BigDecimal totalAmount;

    @Basic(optional = false)
    @Column(name = "currency")
    String currency;

    @Basic(optional = false)
    @Column(name = "status")
    Short status;

    @Basic(optional = false)
    @Column(name = "provider")
    String provider;

    @Column(name = "provider_transaction_id")
    String providerTransactionId;

    @OneToMany(mappedBy = "transactionId")
    @JsonIgnore
    Set<TransactionDetail> transactionDetailSet;
}
