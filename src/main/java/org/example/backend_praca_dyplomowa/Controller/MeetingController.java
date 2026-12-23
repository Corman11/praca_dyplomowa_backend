package org.example.backend_praca_dyplomowa.Controller;


import jakarta.servlet.http.HttpServletRequest;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.example.backend_praca_dyplomowa.DTO.CreateMeetingDTO;
import org.example.backend_praca_dyplomowa.DTO.MeetingVievDetails_DTO;
import org.example.backend_praca_dyplomowa.DTO.Request_User_meetingDTO;
import org.example.backend_praca_dyplomowa.Entity.Meeting;
import org.example.backend_praca_dyplomowa.Entity.User;
import org.example.backend_praca_dyplomowa.Repositories.MeetingRepository;
import org.example.backend_praca_dyplomowa.Services.MeetingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequestMapping("/api/meetings")
@RequiredArgsConstructor
@RestController
public class MeetingController {

    private final MeetingRepository meetingRepository;
    private final MeetingService meetingService;
//
//    @GetMapping("/getUsers")
//    public ResponseEntity<List<Request_User_meetingDTO>> getUsers(){
//
//        return ResponseEntity.ok(meetingService.getUsers());
//
//
//    }



    @PostMapping("/createMeeting")
    public ResponseEntity<?> createMeeting(
            @RequestBody CreateMeetingDTO dto,
            HttpServletRequest request) {

        Long userId = Long.valueOf(
                (String) request.getAttribute("userId")
        );

        meetingService.createMeeting(dto, userId);

        return ResponseEntity.ok().build();
    }

    @PutMapping("/invitation/accept/{invitationID}")
    public ResponseEntity<?> acceptInvitation(@PathVariable Long invitationID){


        System.out.println("=== ACCEPT INVITATION ===");
        System.out.println("Invitation ID: " + invitationID);

        meetingService.accept_Invitation(invitationID);



        return ResponseEntity.ok().build();

    }

    @PutMapping("/invitation/reject/{invitationID}")
    public ResponseEntity<?> rejectInvitation(@PathVariable Long invitationID){

        System.out.println("=== REJECT INVITATION ===");
        System.out.println("Invitation ID: " + invitationID);

        meetingService.decline_Invitation(invitationID);

        return ResponseEntity.ok().build();

    }


    @PutMapping("/cancel/{meetingId}")
    public ResponseEntity<?> cancelMeeting(@PathVariable Long meetingId,  HttpServletRequest request){

        Long userId = Long.valueOf(
                (String) request.getAttribute("userId")
        );



        System.out.println("=== cancel meeting ===");
        System.out.println("meeting ID: " + meetingId);

        meetingService.cancelMeeting(meetingId, userId);

        return ResponseEntity.ok().build();

    }


    @PutMapping("/drop/{invitationId}")
    public ResponseEntity<?> dropInvitation(
            @PathVariable Long invitationId,
            HttpServletRequest request) {

        Long userId = Long.valueOf(
                (String) request.getAttribute("userId")
        );

        meetingService.drop_Invitation(invitationId, userId);

        return ResponseEntity.ok().build();
    }


    @GetMapping("/mettingDetails/{meetingId}")
    public ResponseEntity<MeetingVievDetails_DTO> getMeetingDetails(
            @PathVariable Long meetingId) {

        return ResponseEntity.ok(
                meetingService.getMeetingDetailsDTO(meetingId)
        );
    }
}
