package com.aeromeet.service;

import com.aeromeet.model.SharedFile;
import com.aeromeet.repository.SharedFileRepository;
import com.aeromeet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service public class FileService {
    private static final long MAX_SIZE=10L*1024*1024;
    private final SharedFileRepository files; private final MeetingService meetings; private final UserRepository users; private final Path root;
    public FileService(SharedFileRepository files,MeetingService meetings,UserRepository users,@Value("${app.upload-dir:./data/uploads}") String directory){this.files=files;this.meetings=meetings;this.users=users;this.root=Path.of(directory).toAbsolutePath().normalize();}
    public List<SharedFile> list(String roomId){meetings.require(roomId);return files.findTop50ByRoomIdOrderByCreatedAtDesc(roomId);}
    public SharedFile upload(String roomId,String email,MultipartFile file){
        meetings.require(roomId);
        if(file.isEmpty()||file.getSize()>MAX_SIZE)throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"Choose a file under 10 MB");
        String original=file.getOriginalFilename()==null?"shared-file":Path.of(file.getOriginalFilename()).getFileName().toString();
        String key=UUID.randomUUID().toString();
        try{Files.createDirectories(root);file.transferTo(root.resolve(key));}catch(IOException ex){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"File upload failed");}
        String uploader=users.findByEmail(email).map(user->user.getDisplayName()).orElse(email);
        return files.save(new SharedFile(roomId,original,key,file.getContentType()==null?"application/octet-stream":file.getContentType(),file.getSize(),uploader));
    }
    public SharedFile metadata(String roomId,long id){meetings.require(roomId);return files.findById(id).filter(f->f.getRoomId().equals(roomId)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"File not found"));}
    public Resource download(SharedFile file){Path path=root.resolve(file.getStorageKey()).normalize();if(!path.startsWith(root)||!Files.exists(path))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"File not found");return new FileSystemResource(path);}
}
