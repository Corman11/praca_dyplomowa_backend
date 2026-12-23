package org.example.backend_praca_dyplomowa.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.backend_praca_dyplomowa.DTO.Request_User_meetingDTO;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Setter
@Getter
@Entity
public class Meeting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int likes;
    private LocalDateTime dateTime;


    //Nowe pola
    private String description;

    private Long organizerId;
    private String organizerName;
    ////////

    @OneToMany(
            mappedBy = "meeting",
            cascade = CascadeType.ALL
    )
    private List<MeetingParticipant> participants;


    @ManyToOne
    @JoinColumn(name = "track_id")
    private Track track;
    //private List<User> participants;

    @Column(name = "meeting_cancelled", nullable = false)
    private boolean meetingCancelled = false;

    @Column(nullable = true)
    private boolean trackDeletedByAdmin = false;
    // Getters and setters
}