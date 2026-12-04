package org.example.backend_praca_dyplomowa.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;


@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreateMeetingDTO {
    private String name;

    private LocalDateTime dateTime;

    private String description;



    private List<Long> participantIds;

    private Long trackID;
}
