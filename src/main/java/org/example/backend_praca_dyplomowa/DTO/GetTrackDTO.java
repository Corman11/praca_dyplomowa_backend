package org.example.backend_praca_dyplomowa.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GetTrackDTO {

    private Long id;
    private String name;
    private String creatorNickname;
    private String description;
    private float rating;
    private int likes;
    private LocalDateTime creation_date;
    private String track_type;
    private String coordinates;

    //private List<TrackImageDTO> images;
    private List<TrackImageDTO> images;
    private Boolean contentApprovedByAdmin;
}
