package com.aeromeet.repository;
import com.aeromeet.model.RoomMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RoomMessageRepository extends JpaRepository<RoomMessage,Long> { List<RoomMessage> findTop100ByRoomIdOrderBySentAtAsc(String roomId); }
