package dev.naresh.loanservice.service;

import dev.naresh.loanservice.entity.Underwriting;
import dev.naresh.loanservice.entity.UnderwritingAudit;
import dev.naresh.loanservice.enums.Operation;
import dev.naresh.loanservice.enums.Status;
import dev.naresh.loanservice.exception.UnderWritingAlreadyExistsException;
import dev.naresh.loanservice.exception.UnderwritingNotFoundException;
import dev.naresh.loanservice.repository.UnderwritingAuditRepository;
import dev.naresh.loanservice.repository.UnderwritingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UnderWritingServiceTest {

    @Mock
    private UnderwritingRepository underwritingRepository;

    @Mock
    private UnderwritingAuditRepository underwritingAuditRepository;

    private UnderWritingService underWritingService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        underWritingService =
                new UnderWritingService(
                        tempDir.toString(),
                        underwritingRepository,
                        underwritingAuditRepository
                );
    }

    @Test
    void shouldReturnAllUnderwritings() {

        Underwriting u1 = Underwriting.builder().id(1L).build();
        Underwriting u2 = Underwriting.builder().id(2L).build();

        when(underwritingRepository.findAll())
                .thenReturn(List.of(u1, u2));

        List<Underwriting> result =
                underWritingService.getAllUnderWritings();

        assertEquals(2, result.size());
        verify(underwritingRepository).findAll();
    }

    @Test
    void shouldActivateUnderwritingAndDeactivateCurrentActive() {

        Underwriting currentActive = Underwriting.builder()
                .id(1L)
                .status(Status.ACTIVE)
                .build();

        Underwriting target = Underwriting.builder()
                .id(2L)
                .status(Status.INACTIVE)
                .build();

        when(underwritingRepository.findById(2L))
                .thenReturn(Optional.of(target));

        when(underwritingRepository.findActiveUnderwriting())
                .thenReturn(Optional.of(currentActive));

        Underwriting result =
                underWritingService.activateUnderwriting(2L);

        assertEquals(Status.ACTIVE, result.getStatus());

        verify(underwritingRepository).save(currentActive);
        verify(underwritingAuditRepository, times(2))
                .save(any(UnderwritingAudit.class));
    }

    @Test
    void shouldActivateUnderwritingWhenNoActiveUnderwritingExists() {

        Underwriting target = Underwriting.builder()
                .id(2L)
                .status(Status.INACTIVE)
                .build();

        when(underwritingRepository.findById(2L))
                .thenReturn(Optional.of(target));

        when(underwritingRepository.findActiveUnderwriting())
                .thenReturn(Optional.empty());

        Underwriting result =
                underWritingService.activateUnderwriting(2L);

        assertEquals(Status.ACTIVE, result.getStatus());

        verify(underwritingAuditRepository, times(1))
                .save(any(UnderwritingAudit.class));
    }

    @Test
    void shouldThrowExceptionWhenUnderwritingNotFound() {

        when(underwritingRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                UnderwritingNotFoundException.class,
                () -> underWritingService.activateUnderwriting(100L)
        );
    }

    @Test
    void shouldUploadFileSuccessfully() throws IOException {

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "test.csv",
                        "text/csv",
                        "name,amount".getBytes()
                );

        Underwriting savedUnderwriting =
                Underwriting.builder()
                        .id(1L)
                        .filePath(tempDir.resolve("test.csv").toString())
                        .status(Status.INACTIVE)
                        .build();

        when(underwritingRepository.findByFilePath(any()))
                .thenReturn(Optional.empty());

        when(underwritingRepository.save(any(Underwriting.class)))
                .thenReturn(savedUnderwriting);

        UnderwritingAudit audit =
                UnderwritingAudit.builder()
                        .underwriting(savedUnderwriting)
                        .operation(Operation.UPLOAD)
                        .performedBy("DEFAULT")
                        .build();

        when(underwritingAuditRepository.save(any()))
                .thenReturn(audit);

        String result =
                underWritingService.upload(file);

        assertTrue(result.contains("test.csv"));

        verify(underwritingRepository).save(any(Underwriting.class));
        verify(underwritingAuditRepository).save(any());
    }

    @Test
    void shouldThrowExceptionForNonCsvFile() {

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "test.txt",
                        "text/plain",
                        "data".getBytes()
                );

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> underWritingService.upload(file)
                );

        assertEquals(
                "Only CSV files are allowed",
                exception.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionForEmptyFile() {

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "test.csv",
                        "text/csv",
                        new byte[0]
                );

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> underWritingService.upload(file)
                );

        assertEquals(
                "Uploaded file is empty",
                exception.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionWhenDuplicateFileExists() {

        String filePath =
                tempDir.resolve("test.csv").toString();

        Underwriting existing =
                Underwriting.builder()
                        .id(1L)
                        .filePath(filePath)
                        .build();

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "test.csv",
                        "text/csv",
                        "data".getBytes()
                );

        when(underwritingRepository.findByFilePath(filePath))
                .thenReturn(Optional.of(existing));

        assertThrows(
                UnderWritingAlreadyExistsException.class,
                () -> underWritingService.upload(file)
        );
    }

    @Test
    void shouldDeleteUploadedFileWhenRepositorySaveFails() throws Exception {

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "test.csv",
                        "text/csv",
                        "data".getBytes()
                );

        when(underwritingRepository.findByFilePath(any()))
                .thenReturn(Optional.empty());

        when(underwritingRepository.save(any()))
                .thenThrow(new RuntimeException("DB Error"));

        assertThrows(
                RuntimeException.class,
                () -> underWritingService.upload(file)
        );

        Path uploaded =
                tempDir.resolve("test.csv");

        assertFalse(
                Files.exists(uploaded),
                "File should be deleted on rollback"
        );
    }
}