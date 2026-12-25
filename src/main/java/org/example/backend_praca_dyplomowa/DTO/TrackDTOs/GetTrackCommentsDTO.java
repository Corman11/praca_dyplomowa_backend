package org.example.backend_praca_dyplomowa.DTO.TrackDTOs;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GetTrackCommentsDTO {

    String author;
    String text;
    LocalDateTime date;
    float rating;
}
