package com.aeromeet.controller;
import com.aeromeet.model.SharedFile;
import com.aeromeet.dto.SharedFileResponse;
import com.aeromeet.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;
import java.util.List;
@RestController @RequestMapping("/api/rooms/{roomId}/files")
public class FileController {
    private final FileService files; public FileController(FileService files){this.files=files;}
    @GetMapping public List<SharedFileResponse> list(@PathVariable String roomId){return files.list(roomId).stream().map(FileController::response).toList();}
    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public SharedFileResponse upload(@PathVariable String roomId,@RequestParam("file") MultipartFile file,Authentication auth){return response(files.upload(roomId,auth.getName(),file));}
    @GetMapping("/{fileId}") public ResponseEntity<Resource> download(@PathVariable String roomId,@PathVariable long fileId){SharedFile metadata=files.metadata(roomId,fileId);Resource resource=files.download(metadata);return ResponseEntity.ok().contentType(MediaType.parseMediaType(metadata.getContentType())).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(metadata.getOriginalName(),StandardCharsets.UTF_8).build().toString()).body(resource);}
    private static SharedFileResponse response(SharedFile file){return new SharedFileResponse(file.getId(),file.getOriginalName(),file.getContentType(),file.getSize(),file.getUploadedBy(),file.getCreatedAt());}
}
