package com.example.focuslog.focuslog_backend.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.focuslog.focuslog_backend.model.FileMetadata;
import com.example.focuslog.focuslog_backend.model.Subject;
import com.example.focuslog.focuslog_backend.model.User;
import com.example.focuslog.focuslog_backend.repository.FileMetadataRepository;
import com.example.focuslog.focuslog_backend.repository.SubjectRepository;
import com.example.focuslog.focuslog_backend.repository.TaskRepository;
import com.example.focuslog.focuslog_backend.repository.UserRepository;

import jakarta.annotation.PostConstruct;

@RestController
@CrossOrigin(origins = "*")
public class FileController {

    @Value("${app.uploads-dir:uploads}")
    private String uploadsDirStr;

    private Path uploadsDir;

    @Autowired
    private FileMetadataRepository fileMetadataRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @PostConstruct
    public void init() throws IOException {
        uploadsDir = Paths.get(uploadsDirStr).toAbsolutePath();
        Files.createDirectories(uploadsDir);
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private Subject requireOwnedSubject(Long subjectId) {
        return subjectRepository.findByIdAndOwnerId(subjectId, getCurrentUser().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    private FileMetadata requireOwnedFile(Long fileId) {
        return fileMetadataRepository.findByIdAndSubject_Owner_Id(fileId, getCurrentUser().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    @PostMapping("/api/subjects/{subjectId}/files")
    public ResponseEntity<FileMetadata> uploadFile(
            @PathVariable Long subjectId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "designation", defaultValue = "Other") String designation
    ) throws IOException {
        Subject subject = requireOwnedSubject(subjectId);

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String ext = getExtension(originalName);
        String storedFilename = UUID.randomUUID().toString() + (ext.isEmpty() ? "" : "." + ext);
        Files.copy(file.getInputStream(), uploadsDir.resolve(storedFilename), StandardCopyOption.REPLACE_EXISTING);

        FileMetadata meta = new FileMetadata();
        meta.setOriginalFilename(originalName);
        meta.setStoredFilename(storedFilename);
        meta.setDesignation(designation);
        meta.setSize(file.getSize());
        meta.setContentType(file.getContentType());
        meta.setUploadedAt(Instant.now());
        meta.setSubject(subject);

        return ResponseEntity.ok(fileMetadataRepository.save(meta));
    }

    @GetMapping("/api/subjects/{subjectId}/files")
    public ResponseEntity<List<FileMetadata>> getFilesForSubject(@PathVariable Long subjectId) {
        requireOwnedSubject(subjectId);
        return ResponseEntity.ok(fileMetadataRepository.findBySubject_Id(subjectId));
    }

    @GetMapping("/api/files/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long fileId) throws IOException {
        FileMetadata meta = requireOwnedFile(fileId);

        Path filePath = uploadsDir.resolve(meta.getStoredFilename());
        if (!Files.exists(filePath)) return ResponseEntity.notFound().build();

        Resource resource = new UrlResource(filePath.toUri());
        String contentType = meta.getContentType() != null ? meta.getContentType() : "application/octet-stream";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + meta.getOriginalFilename() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }

    @PutMapping("/api/files/{fileId}/task")
    public ResponseEntity<FileMetadata> setFileTask(
            @PathVariable Long fileId,
            @RequestBody Map<String, Object> body
    ) {
        FileMetadata meta = requireOwnedFile(fileId);

        Object taskIdObj = body.get("taskId");
        if (taskIdObj == null) {
            meta.setTask(null);
        } else {
            Long taskId = ((Number) taskIdObj).longValue();
            // Only allow attaching to a task the current user owns
            taskRepository.findByIdAndSubject_Owner_Id(taskId, getCurrentUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
            taskRepository.findById(taskId).ifPresent(meta::setTask);
        }
        return ResponseEntity.ok(fileMetadataRepository.save(meta));
    }

    @DeleteMapping("/api/files/{fileId}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long fileId) {
        FileMetadata meta = requireOwnedFile(fileId);

        fileMetadataRepository.deleteById(fileId);
        try {
            Files.deleteIfExists(uploadsDir.resolve(meta.getStoredFilename()));
        } catch (IOException ignored) { /* best-effort: DB record is removed regardless */ }

        return ResponseEntity.noContent().build();
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1) : "";
    }
}
