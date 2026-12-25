package org.example.backend_praca_dyplomowa.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String text;

    @OneToOne
    private User user_author;

    @CreationTimestamp
    @Column( name = "comment_creation_date",
            nullable = false,
            updatable = false)
    private LocalDateTime commentCreationDate;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;


}
