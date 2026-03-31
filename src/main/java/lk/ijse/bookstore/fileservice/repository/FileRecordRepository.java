package lk.ijse.bookstore.fileservice.repository;

import lk.ijse.bookstore.fileservice.entity.FileRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileRecordRepository extends JpaRepository<FileRecord, Long> {
    List<FileRecord> findByCategory(String category);
    List<FileRecord> findByReferenceIdAndReferenceType(Long referenceId, String referenceType);
    List<FileRecord> findByContentTypeContaining(String contentType);
}
