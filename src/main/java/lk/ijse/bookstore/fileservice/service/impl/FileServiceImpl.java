package lk.ijse.bookstore.fileservice.service.impl;

import com.google.cloud.storage.*;
import lk.ijse.bookstore.fileservice.dto.FileRecordDTO;
import lk.ijse.bookstore.fileservice.entity.FileRecord;
import lk.ijse.bookstore.fileservice.repository.FileRecordRepository;
import lk.ijse.bookstore.fileservice.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FileServiceImpl implements FileService {

    private final FileRecordRepository fileRecordRepository;
    private final Storage storage;

    @Value("${gcp.storage.bucket-name}")
    private String bucketName;

    @Override
    public FileRecordDTO uploadFile(MultipartFile file, String description, String category,
                                    Long referenceId, String referenceType) {
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        String originalFileName = file.getOriginalFilename();
        String extension = originalFileName != null && originalFileName.contains(".")
                ? originalFileName.substring(originalFileName.lastIndexOf("."))
                : "";
        String storedFileName = UUID.randomUUID() + extension;

        try {
            BlobId blobId = BlobId.of(bucketName, storedFileName);
            BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                    .setContentType(file.getContentType())
                    .build();

            storage.create(blobInfo, file.getBytes());

            // Make publicly readable
            storage.createAcl(blobId, Acl.of(Acl.User.ofAllUsers(), Acl.Role.READER));

            String publicUrl = String.format("https://storage.googleapis.com/%s/%s", bucketName, storedFileName);

            FileRecord record = new FileRecord();
            record.setOriginalFileName(originalFileName);
            record.setStoredFileName(storedFileName);
            record.setContentType(file.getContentType());
            record.setFileSize(file.getSize());
            record.setBucketName(bucketName);
            record.setPublicUrl(publicUrl);
            record.setDescription(description);
            record.setCategory(category);
            record.setReferenceId(referenceId);
            record.setReferenceType(referenceType);

            FileRecord saved = fileRecordRepository.save(record);
            return mapToDTO(saved);

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public FileRecordDTO getFileById(Long id) {
        FileRecord record = fileRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with id: " + id));
        return mapToDTO(record);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileRecordDTO> getAllFiles() {
        return fileRecordRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileRecordDTO> getFilesByCategory(String category) {
        return fileRecordRepository.findByCategory(category).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileRecordDTO> getFilesByReference(Long referenceId, String referenceType) {
        return fileRecordRepository.findByReferenceIdAndReferenceType(referenceId, referenceType).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteFile(Long id) {
        FileRecord record = fileRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with id: " + id));

        BlobId blobId = BlobId.of(record.getBucketName(), record.getStoredFileName());
        storage.delete(blobId);

        fileRecordRepository.deleteById(id);
    }

    private FileRecordDTO mapToDTO(FileRecord record) {
        FileRecordDTO dto = new FileRecordDTO();
        dto.setId(record.getId());
        dto.setOriginalFileName(record.getOriginalFileName());
        dto.setStoredFileName(record.getStoredFileName());
        dto.setContentType(record.getContentType());
        dto.setFileSize(record.getFileSize());
        dto.setBucketName(record.getBucketName());
        dto.setPublicUrl(record.getPublicUrl());
        dto.setDescription(record.getDescription());
        dto.setCategory(record.getCategory());
        dto.setReferenceId(record.getReferenceId());
        dto.setReferenceType(record.getReferenceType());
        dto.setUploadedAt(record.getUploadedAt());
        return dto;
    }
}
