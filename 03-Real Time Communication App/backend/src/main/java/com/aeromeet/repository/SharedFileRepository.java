package com.aeromeet.repository;
import com.aeromeet.model.SharedFile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SharedFileRepository extends JpaRepository<SharedFile,Long>{List<SharedFile> findTop50ByRoomIdOrderByCreatedAtDesc(String roomId);}
