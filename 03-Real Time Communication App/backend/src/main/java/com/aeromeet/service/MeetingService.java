package com.aeromeet.service;

import com.aeromeet.dto.ChatMessage;
import com.aeromeet.model.MeetingRoom;
import com.aeromeet.model.RoomMessage;
import com.aeromeet.repository.MeetingRoomRepository;
import com.aeromeet.repository.RoomMessageRepository;
import com.aeromeet.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.List;

@Service public class MeetingService {
    private final MeetingRoomRepository rooms; private final RoomMessageRepository messages; private final UserRepository users; private final SecureRandom random=new SecureRandom();
    public MeetingService(MeetingRoomRepository rooms,RoomMessageRepository messages,UserRepository users){this.rooms=rooms;this.messages=messages;this.users=users;}
    public MeetingRoom create(String name,String host){String id="AER-"+randomHex(4)+"-"+randomHex(4);return rooms.save(new MeetingRoom(id,name.trim(),host));}
    private String randomHex(int bytes){byte[] b=new byte[bytes];random.nextBytes(b);var out=new StringBuilder();for(byte v:b)out.append(String.format(Locale.ROOT,"%02X",v));return out.toString();}
    public List<MeetingRoom> list(){return rooms.findTop30ByOrderByCreatedAtDesc();}
    public MeetingRoom require(String id){return rooms.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Meeting room not found"));}
    public List<RoomMessage> history(String roomId){require(roomId);return messages.findTop100ByRoomIdOrderBySentAtAsc(roomId);}
    public RoomMessage saveMessage(String roomId,String email,ChatMessage body){require(roomId);String author=users.findByEmail(email).map(user->user.getDisplayName()).orElse(email);return messages.save(new RoomMessage(roomId,author,body.text().trim()));}
}
