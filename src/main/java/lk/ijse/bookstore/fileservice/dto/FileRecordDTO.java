package lk.ijse.bookstore.fileservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileRecordDTO {
    private Long id;
    private String originalFileName;
    private String storedFileName;
    private String contentType;
    private Long fileSize;
    private String bucketName;
    private String publicUrl;
    private String description;
    private String category;
    private Long referenceId;
    private String referenceType;
    private LocalDateTime uploadedAt;
}
