package com.ntt.pojo;

import java.io.Serial;
import java.io.Serializable;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "manage_course")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@ToString(of = "id")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@NamedQueries({
    @NamedQuery(name = "ManageCourse.findAll", query = "SELECT m FROM ManageCourse m"),
    @NamedQuery(name = "ManageCourse.findById", query = "SELECT m FROM ManageCourse m WHERE m.id = :id"),
    @NamedQuery(
            name = "ManageCourse.findByStudentId",
            query = "SELECT m FROM ManageCourse m WHERE m.studentId = :studentId"),
    @NamedQuery(
            name = "ManageCourse.findByCourseId",
            query = "SELECT m FROM ManageCourse m WHERE m.courseId = :courseId"),
    @NamedQuery(name = "ManageCourse.findByStatus", query = "SELECT m FROM ManageCourse m WHERE m.status = :status"),
    @NamedQuery(name = "ManageCourse.findByActive", query = "SELECT m FROM ManageCourse m WHERE m.active = :active")
})
public class ManageCourse extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    Long id;

    @JoinColumn(name = "student_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    User studentId;

    @JoinColumn(name = "course_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    Course courseId;

    @Basic(optional = false)
    @Column(name = "status")
    String status;
}
