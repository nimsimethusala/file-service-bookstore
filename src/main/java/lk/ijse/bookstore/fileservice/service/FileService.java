package lk.ijse.bookstore.fileservice.service;

import lk.ijse.bookstore.fileservice.dto.FileRecordDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {
    FileRecordDTO uploadFile(MultipartFile file, String description, String category,
                             Long referenceId, String referenceType);
    FileRecordDTO getFileById(Long id);
    List<FileRecordDTO> getAllFiles();
    List<FileRecordDTO> getFilesByCategory(String category);
    List<FileRecordDTO> getFilesByReference(Long referenceId, String referenceType);
    void deleteFile(Long id);
}
