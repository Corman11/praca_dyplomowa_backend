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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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

                participant.setStatus(User_Invitation_Status.PENDING);

            meetingParticipantRepository.save(participant);
        }
        MeetingParticipant participant_creator = new MeetingParticipant();

        participant_creator.setMeeting(meeting);
        participant_creator.setUser(userRepository.findById(organizerId)
                .orElseThrow(() ->
                        new RuntimeException("Nie znaleziono organizatora")));
        participant_creator.setStatus(User_Invitation_Status.MEETING_CREATOR);

        meetingParticipantRepository.save(participant_creator);



    }

    public void decline_Invitation(Long invitation_id){
        MeetingParticipant meetingParticipant =
                meetingParticipantRepository.findById(invitation_id)
                        .orElseThrow(() ->
                                new RuntimeException("Nie znaleziono zaproszenia"));

        meetingParticipant.setStatus(User_Invitation_Status.REJECTED);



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

    @Transactional
    public void drop_Invitation(Long invitationId, Long userId) {

        MeetingParticipant participant =
                meetingParticipantRepository.findById(invitationId)
                        .orElseThrow(() ->
                                new RuntimeException("Nie znaleziono zaproszenia"));

        if (!participant.getUser().getId().equals(userId)) {
            throw new RuntimeException(
                    "Nie możesz zrezygnować z cudzego spotkania");
        }

        if (participant.getStatus() != User_Invitation_Status.ACCEPTED) {
            throw new RuntimeException(
                    "Możesz zrezygnować tylko z zaakceptowanego spotkania");
        }

        participant.setStatus(User_Invitation_Status.DROPPED);

        meetingParticipantRepository.save(participant);
    }

    @Transactional
    public void cancelMeeting(Long meetingId, Long userId) {

        Meeting meeting = meetingRepository.findById(meetingId)
                .orElseThrow(() ->
                        new RuntimeException("Nie znaleziono spotkania"));

        if (!meeting.getOrganizerId().equals(userId)) {
            throw new RuntimeException(
                    "Tylko organizator może anulować spotkanie");
        }

        List<MeetingParticipant> participants = meeting.getParticipants();

        for (MeetingParticipant participant : participants) {

            participant.setStatus(User_Invitation_Status.CANCELLED);

            meetingParticipantRepository.save(participant);
        }

        meeting.setMeetingCancelled(true);

        meetingRepository.save(meeting);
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
                meeting.getDateTime(),
                meeting.getDescription(),
                meeting.getOrganizerId(),
                meeting.getOrganizerName(),
                meeting.getTrack() != null ? meeting.getTrack().getId() : null,
                meeting.isMeetingFinished());
    }





    @Transactional
    @Scheduled(fixedRate = 3600000) //every hour
    public void markFinishedMeetings() {
        List<Meeting> meetings = meetingRepository.findAll();


        for (Meeting meeting : meetings) {
            if (!meeting.isMeetingFinished() && meeting.getDateTime().isBefore(LocalDateTime.now().minusDays(1))) {
                meeting.setMeetingFinished(true);
                meetingRepository.save(meeting);
            }
        }
    }


}
