package lk.ijse.bookstore.fileservice.controller;

import lk.ijse.bookstore.fileservice.dto.FileRecordDTO;
import lk.ijse.bookstore.fileservice.dto.ResponseDTO;
import lk.ijse.bookstore.fileservice.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*")
public class FileController {

    private final FileService fileService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseDTO<FileRecordDTO>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "referenceId", required = false) Long referenceId,
            @RequestParam(value = "referenceType", required = false) String referenceType) {

        FileRecordDTO result = fileService.uploadFile(file, description, category, referenceId, referenceType);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResponseDTO<>(201, "File uploaded successfully", result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseDTO<FileRecordDTO>> getFileById(@PathVariable Long id) {
        return ResponseEntity.ok(new ResponseDTO<>(200, "File retrieved", fileService.getFileById(id)));
    }

    @GetMapping
    public ResponseEntity<ResponseDTO<List<FileRecordDTO>>> getAllFiles() {
        return ResponseEntity.ok(new ResponseDTO<>(200, "Files retrieved", fileService.getAllFiles()));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ResponseDTO<List<FileRecordDTO>>> getFilesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(new ResponseDTO<>(200, "Files retrieved", fileService.getFilesByCategory(category)));
    }

    @GetMapping("/reference")
    public ResponseEntity<ResponseDTO<List<FileRecordDTO>>> getFilesByReference(
            @RequestParam Long referenceId,
            @RequestParam String referenceType) {
        return ResponseEntity.ok(new ResponseDTO<>(200, "Files retrieved",
                fileService.getFilesByReference(referenceId, referenceType)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseDTO<Void>> deleteFile(@PathVariable Long id) {
        fileService.deleteFile(id);
        return ResponseEntity.ok(new ResponseDTO<>(200, "File deleted successfully", null));
    }

    @GetMapping("/health")
    public ResponseEntity<ResponseDTO<String>> health() {
        return ResponseEntity.ok(new ResponseDTO<>(200, "File Service is running", "UP"));
    }
}
