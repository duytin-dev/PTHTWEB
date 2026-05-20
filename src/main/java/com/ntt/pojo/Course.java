package com.ntt.pojo;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Set;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@ToString(of = "id")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@NamedQueries({
    @NamedQuery(name = "Course.findAll", query = "SELECT c FROM Course c"),
    @NamedQuery(name = "Course.findById", query = "SELECT c FROM Course c WHERE c.id = :id"),
    @NamedQuery(
            name = "Course.findByInstructorId",
            query = "SELECT c FROM Course c WHERE c.instructorId = :instructorId"),
    @NamedQuery(name = "Course.findByCategoryId", query = "SELECT c FROM Course c WHERE c.categoryId = :categoryId"),
    @NamedQuery(name = "Course.findBySubject", query = "SELECT c FROM Course c WHERE c.subject = :subject"),
    @NamedQuery(name = "Course.findByImage", query = "SELECT c FROM Course c WHERE c.image = :image"),
    @NamedQuery(name = "Course.findByVideo", query = "SELECT c FROM Course c WHERE c.video = :video"),
    @NamedQuery(name = "Course.findByDuration", query = "SELECT c FROM Course c WHERE c.duration = :duration"),
    @NamedQuery(name = "Course.findByPrice", query = "SELECT c FROM Course c WHERE c.price = :price"),
    @NamedQuery(name = "Course.findByActive", query = "SELECT c FROM Course c WHERE c.active = :active")
})
public class Course extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    Long id;

    @JoinColumn(name = "instructor_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    User instructorId;

    @JoinColumn(name = "category_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    Category categoryId;

    @Basic(optional = false)
    @Column(name = "subject")
    String subject;

    @Basic(optional = false)
    @Column(name = "description")
    String description;

    @Column(name = "image")
    String image;

    @Column(name = "video")
    String video;

    @Column(name = "duration")
    Integer duration;

    @Column(name = "price")
    BigDecimal price;

    @OneToMany(mappedBy = "courseId")
    @JsonIgnore
    Set<Lesson> lessonSet;

    @OneToMany(mappedBy = "courseId")
    @JsonIgnore
    Set<ManageCourse> manageCourseSet;

    @OneToMany(mappedBy = "courseId")
    @JsonIgnore
    Set<TransactionDetail> transactionDetailSet;
}
