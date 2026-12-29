package org.example.backend_praca_dyplomowa.DTO;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.backend_praca_dyplomowa.Entity.User_Invitation_Status;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class InvitationDTO {

    private Long id;
    private String name;
    private LocalDateTime dateTime;
    private User_Invitation_Status status;
    private String track_name;
    private Boolean isFinished;
    private Long meetingID;

}
