package org.example.backend_praca_dyplomowa.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.backend_praca_dyplomowa.Entity.MeetingParticipant;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MeetingVievDetails_DTO {

    private List<MeetingParticipantDTO> participants;



    private String description;

    private Long organizerId;
    private String organizerName;

    private Long trackId;
}
