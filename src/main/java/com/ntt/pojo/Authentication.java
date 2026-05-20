package com.ntt.pojo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "authentications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@ToString(of = "id")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@NamedQueries({
    @NamedQuery(name = "Authentication.findAll", query = "SELECT a FROM Authentication a"),
    @NamedQuery(name = "Authentication.findById", query = "SELECT a FROM Authentication a WHERE a.id = :id"),
    @NamedQuery(
            name = "Authentication.findByUserId",
            query = "SELECT a FROM Authentication a WHERE a.userId = :userId"),
    @NamedQuery(
            name = "Authentication.findByProvider",
            query = "SELECT a FROM Authentication a WHERE a.provider = :provider"),
    @NamedQuery(name = "Authentication.findByUid", query = "SELECT a FROM Authentication a WHERE a.uid = :uid"),
    @NamedQuery(
            name = "Authentication.findByAccessToken",
            query = "SELECT a FROM Authentication a WHERE a.accessToken = :accessToken"),
    @NamedQuery(
            name = "Authentication.findByRefreshToken",
            query = "SELECT a FROM Authentication a WHERE a.refreshToken = :refreshToken"),
    @NamedQuery(
            name = "Authentication.findByExpiresAt",
            query = "SELECT a FROM Authentication a WHERE a.expiresAt = :expiresAt"),
    @NamedQuery(name = "Authentication.findByActive", query = "SELECT a FROM Authentication a WHERE a.active = :active")
})
public class Authentication extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    Long id;

    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    @JsonIgnore
    User userId;

    @Basic(optional = false)
    @Column(name = "provider")
    String provider;

    @Basic(optional = false)
    @Column(name = "uid")
    String uid;

    @Basic(optional = false)
    @Column(name = "access_token")
    String accessToken;

    @Column(name = "refresh_token")
    String refreshToken;

    @Column(name = "expires_at")
    @Temporal(TemporalType.TIMESTAMP)
    Date expiresAt;
}
