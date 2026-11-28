package com.aeromeet.repository;
import com.aeromeet.model.MeetingRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MeetingRoomRepository extends JpaRepository<MeetingRoom,String> { List<MeetingRoom> findTop30ByOrderByCreatedAtDesc(); }
