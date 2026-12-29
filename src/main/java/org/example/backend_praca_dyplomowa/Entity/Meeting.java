package org.example.backend_praca_dyplomowa.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

    @NotBlank(message = "nazwa wymagana")
    @Size(max = 60)
    private String name;
    private int likes;

    @NotNull
    private LocalDateTime dateTime;


    //Nowe pola
    @Size(max = 200)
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

    @Column(name = "meeting_finished", nullable = false)
    private boolean meetingFinished = false;


    @Column(nullable = true)
    private boolean trackDeletedByAdmin = false;
    // Getters and setters
}