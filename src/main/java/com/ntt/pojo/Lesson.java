package com.ntt.pojo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Set;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "lesson")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@ToString(of = "id")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@NamedQueries({
    @NamedQuery(name = "Lesson.findAll", query = "SELECT l FROM Lesson l"),
    @NamedQuery(name = "Lesson.findById", query = "SELECT l FROM Lesson l WHERE l.id = :id"),
    @NamedQuery(name = "Lesson.findByCourseId", query = "SELECT l FROM Lesson l WHERE l.courseId = :courseId"),
    @NamedQuery(name = "Lesson.findBySubject", query = "SELECT l FROM Lesson l WHERE l.subject = :subject"),
    @NamedQuery(name = "Lesson.findByImage", query = "SELECT l FROM Lesson l WHERE l.image = :image"),
    @NamedQuery(name = "Lesson.findByVideo", query = "SELECT l FROM Lesson l WHERE l.video = :video"),
    @NamedQuery(name = "Lesson.findByOrder", query = "SELECT l FROM Lesson l WHERE l.lessonOrder = :lessonOrder"),
    @NamedQuery(name = "Lesson.findByActive", query = "SELECT l FROM Lesson l WHERE l.active = :active")
})
public class Lesson extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    Long id;

    @JoinColumn(name = "course_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    Course courseId;

    @Basic(optional = false)
    @Column(name = "subject")
    String subject;

    @Basic(optional = false)
    @Column(name = "content")
    String content;

    @Column(name = "image")
    String image;

    @Column(name = "video")
    String video;

    @Column(name = "\"order\"")
    Integer lessonOrder;

    @ManyToMany
    @JoinTable(
            name = "lesson_tag",
            joinColumns = @JoinColumn(name = "lesson_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    Set<Tag> tagSet;

    @OneToMany(mappedBy = "lessonId")
    @JsonIgnore
    Set<LessonProgress> lessonProgressSet;

    @OneToMany(mappedBy = "lessonId")
    @JsonIgnore
    Set<Comment> commentSet;
}
