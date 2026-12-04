package org.example.backend_praca_dyplomowa.Repositories;

import org.example.backend_praca_dyplomowa.Entity.MeetingParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeetingParticipantRepository  extends JpaRepository<MeetingParticipant,Long> {

    List<MeetingParticipant> findByUser_Id(Long userId);


}
