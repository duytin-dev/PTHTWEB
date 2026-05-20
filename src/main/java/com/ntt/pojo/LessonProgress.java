package com.ntt.pojo;

import java.io.Serial;
import java.io.Serializable;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "lesson_progress")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@ToString(of = "id")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@NamedQueries({
    @NamedQuery(name = "LessonProgress.findAll", query = "SELECT l FROM LessonProgress l"),
    @NamedQuery(name = "LessonProgress.findById", query = "SELECT l FROM LessonProgress l WHERE l.id = :id"),
    @NamedQuery(
            name = "LessonProgress.findByStudentId",
            query = "SELECT l FROM LessonProgress l WHERE l.studentId = :studentId"),
    @NamedQuery(
            name = "LessonProgress.findByLessonId",
            query = "SELECT l FROM LessonProgress l WHERE l.lessonId = :lessonId"),
    @NamedQuery(
            name = "LessonProgress.findByStatus",
            query = "SELECT l FROM LessonProgress l WHERE l.status = :status"),
    @NamedQuery(name = "LessonProgress.findByActive", query = "SELECT l FROM LessonProgress l WHERE l.active = :active")
})
public class LessonProgress extends BaseEntity implements Serializable {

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

    @JoinColumn(name = "lesson_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    Lesson lessonId;

    @Basic(optional = false)
    @Column(name = "status")
    String status;
}
