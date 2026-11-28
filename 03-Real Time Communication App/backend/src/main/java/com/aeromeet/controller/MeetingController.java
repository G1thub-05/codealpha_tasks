package com.aeromeet.controller;
import com.aeromeet.dto.CreateRoomRequest;
import com.aeromeet.model.MeetingRoom;
import com.aeromeet.model.RoomMessage;
import com.aeromeet.service.MeetingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/rooms")
public class MeetingController {
 private final MeetingService meetings; public MeetingController(MeetingService meetings){this.meetings=meetings;}
 @PostMapping public MeetingRoom create(@Valid @RequestBody CreateRoomRequest request,Authentication auth){return meetings.create(request.name(),auth.getName());}
 @GetMapping public List<MeetingRoom> list(){return meetings.list();}
 @GetMapping("/{roomId}") public MeetingRoom get(@PathVariable String roomId){return meetings.require(roomId);}
 @GetMapping("/{roomId}/messages") public List<RoomMessage> history(@PathVariable String roomId){return meetings.history(roomId);}
}
