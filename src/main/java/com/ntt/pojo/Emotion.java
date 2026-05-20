package com.ntt.pojo;

import java.io.Serial;
import java.io.Serializable;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "emotions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@ToString(of = "id")
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@NamedQueries({
    @NamedQuery(name = "Emotion.findAll", query = "SELECT e FROM Emotion e"),
    @NamedQuery(name = "Emotion.findById", query = "SELECT e FROM Emotion e WHERE e.id = :id"),
    @NamedQuery(name = "Emotion.findByUserId", query = "SELECT e FROM Emotion e WHERE e.userId = :userId"),
    @NamedQuery(
            name = "Emotion.findByContentType",
            query = "SELECT e FROM Emotion e WHERE e.contentType = :contentType"),
    @NamedQuery(name = "Emotion.findByObjectId", query = "SELECT e FROM Emotion e WHERE e.objectId = :objectId"),
    @NamedQuery(name = "Emotion.findByType", query = "SELECT e FROM Emotion e WHERE e.type = :type"),
    @NamedQuery(name = "Emotion.findByActive", query = "SELECT e FROM Emotion e WHERE e.active = :active")
})
public class Emotion extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    Long id;

    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @ManyToOne(optional = false)
    User userId;

    @Basic(optional = false)
    @Column(name = "content_type")
    String contentType;

    @Basic(optional = false)
    @Column(name = "object_id")
    Long objectId;

    @Basic(optional = false)
    @Column(name = "type")
    Short type;
}
