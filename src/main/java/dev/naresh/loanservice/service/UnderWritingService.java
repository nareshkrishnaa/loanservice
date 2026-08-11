package dev.naresh.loanservice.service;


import dev.naresh.loanservice.entity.Underwriting;
import dev.naresh.loanservice.entity.UnderwritingAudit;
import dev.naresh.loanservice.enums.Operation;
import dev.naresh.loanservice.enums.Status;
import dev.naresh.loanservice.exception.UnderWritingAlreadyExistsException;
import dev.naresh.loanservice.exception.UnderwritingNotFoundException;
import dev.naresh.loanservice.repository.UnderwritingAuditRepository;
import dev.naresh.loanservice.repository.UnderwritingRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import javax.swing.text.html.Option;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class UnderWritingService {

    private String uploadPath;
    private UnderwritingRepository underwritingRepository;
    private UnderwritingAuditRepository underwritingAuditRepository;
    private final S3Service s3Service;

    public UnderWritingService(@Value("${loan.upload.path}") String uploadPath, UnderwritingRepository underwritingRepository, UnderwritingAuditRepository underwritingAuditRepository, S3Service s3Service) {
        this.uploadPath = uploadPath;
        this.underwritingRepository = underwritingRepository;
        this.underwritingAuditRepository = underwritingAuditRepository;
        this.s3Service = s3Service;
    }

    public List<Underwriting> getAllUnderWritings() {
        return underwritingRepository.findAll();
    }

    @Transactional
    public Underwriting activateUnderwriting(Long id) {
        Underwriting underwriting = underwritingRepository
                .findById(id)
                .orElseThrow(() -> new UnderwritingNotFoundException(String.format("Underwriting not found with id : %d", id)));
        //check if any underwriting is active and deactivate them
        Optional<Underwriting> activeUnderwriting =
                underwritingRepository.findActiveUnderwriting();

        if (activeUnderwriting.isPresent()) {
            Underwriting currentlyActive = activeUnderwriting.get();
            currentlyActive.setStatus(Status.INACTIVE);
            underwritingRepository.save(currentlyActive);
            // log in audit
            UnderwritingAudit underwritingAudit = UnderwritingAudit.builder().underwriting(currentlyActive).operation(Operation.DEACTIVATE).performedBy("DEFAULT").build();
            underwritingAuditRepository.save(underwritingAudit);
        }

        underwriting.setStatus(Status.ACTIVE);
        UnderwritingAudit underwritingAudit = UnderwritingAudit.builder().underwriting(underwriting).operation(Operation.ACTIVATE).performedBy("DEFAULT").build();
        underwritingAuditRepository.save(underwritingAudit);
        return underwriting;
    }

    @Transactional
    public String upload(MultipartFile file) throws IOException {

        Path uploadDir = Paths.get(uploadPath);
        Files.createDirectories(uploadDir);

        String fileName = Objects.requireNonNull(file.getOriginalFilename());

        Path filePath = uploadDir.resolve(fileName);

        if (!fileName.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException(
                    "Only CSV files are allowed"
            );
        }

        if (file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Uploaded file is empty"
            );
        }

        underwritingRepository.findByFilePath(filePath.toString())
                .ifPresent(u -> {
                    throw new UnderWritingAlreadyExistsException(
                            "Underwriting file already exists with id: "
                                    + u.getId()
                    );
                });


        Path uploadedFile = null;

        try {

            Files.copy(file.getInputStream(), filePath);
            uploadedFile = filePath;

            Underwriting underwriting = Underwriting.builder()
                    .filePath(filePath.toString()).status(Status.INACTIVE)
                    .build();

            Underwriting savedUnderwritingEntity =
                    underwritingRepository.save(underwriting);

            UnderwritingAudit underwritingAudit =
                    UnderwritingAudit.builder()
                            .underwriting(savedUnderwritingEntity)
                            .operation(Operation.UPLOAD)
                            .performedBy("DEFAULT")
                            .build();

            UnderwritingAudit savedUnderwritingAuditEntity =
                    underwritingAuditRepository.save(underwritingAudit);

            return "Saved to: "
                    + savedUnderwritingAuditEntity
                    .getUnderwriting()
                    .getFilePath();

        } catch (Exception ex) {

            if (uploadedFile != null) {
                try {
                    Files.deleteIfExists(uploadedFile);
                } catch (IOException cleanupException) {
                    // log cleanup failure
                    cleanupException.printStackTrace();
                }
            }

            throw ex;
        }
    }

}
