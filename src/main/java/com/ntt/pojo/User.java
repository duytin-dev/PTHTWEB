package com.ntt.pojo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.Set;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@ToString(of = "id")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@NamedQueries({
    @NamedQuery(name = "User.findAll", query = "SELECT u FROM User u"),
    @NamedQuery(name = "User.findById", query = "SELECT u FROM User u WHERE u.id = :id"),
    @NamedQuery(name = "User.findByUsername", query = "SELECT u FROM User u WHERE u.username = :username"),
    @NamedQuery(name = "User.findByEmail", query = "SELECT u FROM User u WHERE u.email = :email"),
    @NamedQuery(name = "User.findByPassword", query = "SELECT u FROM User u WHERE u.password = :password"),
    @NamedQuery(name = "User.findByFirstName", query = "SELECT u FROM User u WHERE u.firstName = :firstName"),
    @NamedQuery(name = "User.findByLastName", query = "SELECT u FROM User u WHERE u.lastName = :lastName"),
    @NamedQuery(name = "User.findByAvatar", query = "SELECT u FROM User u WHERE u.avatar = :avatar"),
    @NamedQuery(name = "User.findByRole", query = "SELECT u FROM User u WHERE u.role = :role"),
    @NamedQuery(name = "User.findByIsVerified", query = "SELECT u FROM User u WHERE u.isVerified = :isVerified"),
    @NamedQuery(name = "User.findByVerifiedAt", query = "SELECT u FROM User u WHERE u.verifiedAt = :verifiedAt"),
    @NamedQuery(name = "User.findByVerifiedBy", query = "SELECT u FROM User u WHERE u.verifiedBy = :verifiedBy"),
    // @NamedQuery(name = "User.findByIsActive", query = "SELECT u FROM User u WHERE u.isActive = :isActive"),
    @NamedQuery(name = "User.findByDateJoined", query = "SELECT u FROM User u WHERE u.dateJoined = :dateJoined"),
    @NamedQuery(name = "User.findByActive", query = "SELECT u FROM User u WHERE u.active = :active")
})
public class User extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    Long id;

    @Basic(optional = false)
    @Column(name = "username")
    String username;

    @Basic(optional = false)
    @Column(name = "email")
    String email;

    @Basic(optional = false)
    @Column(name = "password")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    String password;

    @Basic(optional = false)
    @Column(name = "first_name")
    String firstName;

    @Basic(optional = false)
    @Column(name = "last_name")
    String lastName;

    @Column(name = "avatar")
    String avatar;

    @Basic(optional = false)
    @Column(name = "role")
    String role;

    @Column(name = "is_verified")
    Boolean isVerified;

    @Column(name = "verified_at")
    @Temporal(TemporalType.TIMESTAMP)
    Date verifiedAt;

    @JoinColumn(name = "verified_by", referencedColumnName = "id")
    @ManyToOne
    User verifiedBy;

    // @Column(name = "is_active")
    // Boolean isActive;

    @Column(name = "date_joined")
    @Temporal(TemporalType.TIMESTAMP)
    Date dateJoined;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    Set<Authentication> authenticationSet;

    @OneToMany(mappedBy = "instructorId")
    @JsonIgnore
    Set<Course> courseSet;

    @OneToMany(mappedBy = "studentId")
    @JsonIgnore
    Set<ManageCourse> manageCourseSet;

    @OneToMany(mappedBy = "studentId")
    @JsonIgnore
    Set<LessonProgress> lessonProgressSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    Set<Comment> commentSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    Set<Emotion> emotionSet;

    @OneToMany(mappedBy = "userId")
    @JsonIgnore
    Set<Transaction> transactionSet;
}
