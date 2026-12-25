package org.example.backend_praca_dyplomowa.Controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.backend_praca_dyplomowa.Component.FilterJWTAuthentication;
import org.example.backend_praca_dyplomowa.DTO.Admin.AdminMessageDTO;
import org.example.backend_praca_dyplomowa.DTO.InvitationDTO;
import org.example.backend_praca_dyplomowa.DTO.MeetingViev_DTO;
import org.example.backend_praca_dyplomowa.DTO.Request_User_meetingDTO;
import org.example.backend_praca_dyplomowa.Entity.Meeting;
import org.example.backend_praca_dyplomowa.Entity.User;
import org.example.backend_praca_dyplomowa.Repositories.MeetingRepository;
import org.example.backend_praca_dyplomowa.Services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RequestMapping("/api/user")
@Controller
public class UserController {

    FilterJWTAuthentication filterJWTAuthentication;

    @Autowired
    UserService userService;
    @Autowired
    private MeetingRepository meetingRepository;


    @GetMapping("/me")
    public ResponseEntity<?> login(HttpServletRequest request) {
        // Get JWT token from HTTP request

        String userId = (String) request.getAttribute("userId");
        String email = (String) request.getAttribute("email");
        String role = (String) request.getAttribute("role");



        if (userId == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Użytkownik niezalogowany"));
        }

        return ResponseEntity.ok(Map.of(
                "userId", userId,
                "email", email,
                "role", role
        ));
    }

    @GetMapping("/myInvitations")
    public ResponseEntity<List<InvitationDTO>> getMyInvitations(HttpServletRequest request){

        Long userId = Long.valueOf(
        (String) request.getAttribute("userId")
        );

        List<InvitationDTO> meetingIMMMINVITEDTO = userService.meetingImInvitedTo(userId);

//        List<InvitationDTO> invitations = meetingIMMMINVITEDTO.stream()
//                .map(meeting -> new InvitationDTO(
//                        meeting.getName(),
//                        meeting.getDateTime()
//                ))
//                .toList();

        System.out.println("Pobrano moje meetingi");

        return ResponseEntity.ok(meetingIMMMINVITEDTO);

    }

    @GetMapping("/getUsers")
    public ResponseEntity<List<Request_User_meetingDTO>> getUsers(HttpServletRequest request){

        Long userId = Long.valueOf(
                (String) request.getAttribute("userId")
        );

        List<User> users = userService.getAllUsers(userId);

        List<Request_User_meetingDTO> usersDataForUser = users.stream()
                .map(user -> new Request_User_meetingDTO(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail()
                )).toList();


        return ResponseEntity.ok(usersDataForUser);

    }

    @GetMapping("/getAdminMessages")
    public ResponseEntity<List<AdminMessageDTO>> getAdminMessages(HttpServletRequest request){

        List<AdminMessageDTO> adminMessages = userService.getAdminMessages()
                .stream()
                .map(message -> new AdminMessageDTO(
                        message.getTitle(),
                        message.getMessage(),
                        message.getDateTime()
                ))
                .toList();


        return ResponseEntity.ok(adminMessages);

    }

//    @GetMapping("/myMeetings/{id}")
//    public ResponseEntity<MeetingViev_DTO> getMyMeetings(@RequestHeader long id){
//
//        List<Meeting> meetings = userService.meetingImInvitedTo(id);
//
//        List<MeetingViev_DTO> response = meetings.stream()
//                .map(meeting -> new MeetingViev_DTO(meeting.getId(), meeting.getName(), meeting.getParticipants().size()))
//                .toList();
//
//        return new ResponseEntity<>(
//                new MeetingViev_DTO(response),
//                org.springframework.http.HttpStatus.OK
//        );
//
//    }

    //PutMapping

    //PutMapping


//    @PostMapping("/meeting_create")
//    public String create_meeting() {
//        return "login";
//    }


    //Tymczasowe
//    do implementacji nalezy dac obsługe map
//    @PostMapping("/track_create")
//    public String create_track() {
//        return "login";
//    }



}


