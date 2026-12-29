package org.example.backend_praca_dyplomowa.Services;


import org.example.backend_praca_dyplomowa.DTO.InvitationDTO;
import org.example.backend_praca_dyplomowa.Entity.*;
import org.example.backend_praca_dyplomowa.Repositories.AdminMessageRepository;
import org.example.backend_praca_dyplomowa.Repositories.MeetingParticipantRepository;
import org.example.backend_praca_dyplomowa.Repositories.MeetingRepository;
import org.example.backend_praca_dyplomowa.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Autowired
    AdminMessageRepository adminMessageRepository;

    @Transactional(readOnly = true)
    public List<InvitationDTO> meetingImInvitedTo(Long id) {
        return meetingParticipantRepository.findByUser_Id(id)
                .stream()
                .map(participant -> new InvitationDTO(
                        participant.getId(),
                        participant.getMeeting().getName(),
                        participant.getMeeting().getDateTime(),
                        participant.getStatus(),
                        participant.getMeeting().getTrack() != null
                                ? participant.getMeeting().getTrack().getName()
                                : "Brak przypisanego szlaku",
                        participant.getMeeting().isMeetingFinished(),
                        participant.getMeeting().getId()
                ))
                .toList();
    }


    public List<User> getAllUsers(Long id){
        return userRepository.findAllByIdNot(id);
    }

    public List<AdminMessage> getAdminMessages() {
        return adminMessageRepository.findAll(
                PageRequest.of(
                        0,
                        5,
                        Sort.by(Sort.Direction.DESC, "dateTime")
                )
        ).getContent();
    }
    //Decline ivitation

    //

//    public User registerUser(){
//
//    }
}
