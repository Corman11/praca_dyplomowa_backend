package org.example.backend_praca_dyplomowa.Services;


import lombok.AllArgsConstructor;
import org.example.backend_praca_dyplomowa.DTO.CreateMeetingDTO;
import org.example.backend_praca_dyplomowa.DTO.MeetingParticipantDTO;
import org.example.backend_praca_dyplomowa.DTO.MeetingVievDetails_DTO;
import org.example.backend_praca_dyplomowa.DTO.Request_User_meetingDTO;
import org.example.backend_praca_dyplomowa.Entity.*;
import org.example.backend_praca_dyplomowa.Repositories.MeetingParticipantRepository;
import org.example.backend_praca_dyplomowa.Repositories.MeetingRepository;
import org.example.backend_praca_dyplomowa.Repositories.TrackRepository;
import org.example.backend_praca_dyplomowa.Repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class MeetingService {



    private final MeetingRepository meetingRepository;
    private final UserRepository userRepository;
    private final TrackRepository trackRepository;
    private final MeetingParticipantRepository meetingParticipantRepository;

//    public List<Request_User_meetingDTO> getUsers(){
//       List<User> all_users = userRepository.findAll();
//
//       return all_users.stream()
//               .map(user -> new Request_User_meetingDTO(user.getName(), user.getEmail())
//               ).toList();
//    }


    //GAYYYYYYYYYYYYYYy
//    public void createMeeting(List<User> invitedUsers, String meetingName) {
//        // Create a new Meeting object
//        Meeting meeting = new Meeting();
//        meeting.setName(meetingName);
//        meeting.setParticipants(invitedUsers);
//
//        // Save the meeting to the database
//        meetingRepository.save(meeting);
//
//
//    }

    public void createMeeting(CreateMeetingDTO dto, Long organizerId) {


        List<User> users =
                userRepository.findAllById(dto.getParticipantIds());

        Track track = trackRepository.findById(dto.getTrackID())
                .orElseThrow(() ->
                        new RuntimeException("Nie znaleziono tracka"));

        Meeting meeting = new Meeting();

        meeting.setName(dto.getName());
        meeting.setDateTime(dto.getDateTime());

        meeting.setDescription(dto.getDescription());

        meeting.setTrack(track);

        meeting.setOrganizerId(organizerId);

        meeting.setOrganizerName(userRepository.findById(organizerId)
                .orElseThrow(() ->
                        new RuntimeException("Nie znaleziono organizatora"))
                .getUsername());


        meetingRepository.save(meeting);

        for (User user : users) {



            MeetingParticipant participant = new MeetingParticipant();

            participant.setMeeting(meeting);
            participant.setUser(user);
            if (user.getId().equals(organizerId)) {
                participant.setStatus(User_Invitation_Status.MEETING_CREATOR);
            }else {
                participant.setStatus(User_Invitation_Status.PENDING);
            }
            meetingParticipantRepository.save(participant);
        }
        MeetingParticipant participant = new MeetingParticipant();

        participant.setMeeting(meeting);
        participant.setUser(userRepository.findById(organizerId)
                .orElseThrow(() ->
                        new RuntimeException("Nie znaleziono organizatora")));
        participant.setStatus(User_Invitation_Status.MEETING_CREATOR);


    }

    public void decline_Invitation(Long invitation_id){
        MeetingParticipant meetingParticipant =
                meetingParticipantRepository.findById(invitation_id)
                        .orElseThrow(() ->
                                new RuntimeException("Nie znaleziono zaproszenia"));


        meetingParticipantRepository.save(meetingParticipant);
    }




    //Accept Invitation

    public void accept_Invitation(Long invitation_id){
        MeetingParticipant meetingParticipant =
                meetingParticipantRepository.findById(invitation_id)
                        .orElseThrow(() ->
                                new RuntimeException("Nie znaleziono zaproszenia"));

        meetingParticipant.setStatus(User_Invitation_Status.ACCEPTED);

        meetingParticipantRepository.save(meetingParticipant);
    }



    @Transactional(readOnly = true)
    public MeetingVievDetails_DTO getMeetingDetailsDTO(Long meetingId) {

        Meeting meeting = meetingRepository.getById(meetingId);
        List<MeetingParticipantDTO> participants =
                meeting.getParticipants()
                        .stream()
                        .map(p -> new MeetingParticipantDTO(
                                p.getUser().getId(),
                                p.getUser().getUsername(),
                                p.getStatus().toString()
                        ))
                        .toList();

        return new MeetingVievDetails_DTO(
                participants,
                meeting.getDescription(),
                meeting.getOrganizerId(),
                meeting.getOrganizerName());
    }


}
