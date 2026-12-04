package org.example.backend_praca_dyplomowa.Services;


import org.example.backend_praca_dyplomowa.DTO.InvitationDTO;
import org.example.backend_praca_dyplomowa.Entity.Meeting;
import org.example.backend_praca_dyplomowa.Entity.MeetingParticipant;
import org.example.backend_praca_dyplomowa.Entity.User;
import org.example.backend_praca_dyplomowa.Entity.User_Invitation_Status;
import org.example.backend_praca_dyplomowa.Repositories.MeetingParticipantRepository;
import org.example.backend_praca_dyplomowa.Repositories.MeetingRepository;
import org.example.backend_praca_dyplomowa.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

//UserActions
@Service
public class UserService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    MeetingRepository meetingRepository;

    @Autowired
    MeetingParticipantRepository meetingParticipantRepository;


    public List<InvitationDTO> meetingImInvitedTo(Long Id){
//        List<Meeting> meetings = meetingRepository.findAll();
//
//
//        return  meetings.stream()
//                .filter(meeting -> meeting.getParticipants().contains(userRepository.findById(Id).orElse(null)))
//                .toList();


//        return meetingRepository.findByParticipants_User_Id(Id);

        return meetingParticipantRepository.findByUser_Id(Id)
                .stream()
                .map(participant -> new InvitationDTO(
                        participant.getId(),
                        participant.getMeeting().getName(),
                        participant.getMeeting().getDateTime(),
                        participant.getStatus(),
                        participant.getMeeting().getTrack() != null
                                ? participant.getMeeting().getTrack().getName()
                                : "Brak przypisanego szlaku"
                ))
                .toList();

    }


    public List<User> getAllUsers(Long id){
        return userRepository.findAllByIdNot(id);
    }

    //Decline ivitation

    //

//    public User registerUser(){
//
//    }
}
