package org.example.backend_praca_dyplomowa.Repositories;

import org.example.backend_praca_dyplomowa.Entity.Meeting;
import org.example.backend_praca_dyplomowa.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeetingRepository extends JpaRepository<Meeting,Long> {
    public boolean existsByIdAndParticipantsContaining(Long meetingId, User user);
    List<Meeting> findByParticipants_User_Id(Long userId);

}
