package org.example.backend_praca_dyplomowa.Entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Track {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String creatorNickname;

    private Long creatorId;


    private String description;


    private float rating = 0;

    private Integer ratingCount = 0;

    @Column(name = "creation_date")
    private LocalDateTime creationDate = LocalDateTime.now();

    private String track_type;

    private int likes = 0;

    @OneToMany(
            mappedBy = "track",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<TrackImage> images = new ArrayList<>();


    @OneToMany(mappedBy = "track")
    private List<Meeting> meetings = new ArrayList<>();
    // Getters and setters

    @Lob
    @Column(columnDefinition = "TEXT")
    private String coordinatesRoute;


    @OneToMany(mappedBy = "track")
    private List<TrackRating> ratings = new ArrayList<>();

    @Column(nullable = true)
    private Boolean content_approved_by_admin = null;


}