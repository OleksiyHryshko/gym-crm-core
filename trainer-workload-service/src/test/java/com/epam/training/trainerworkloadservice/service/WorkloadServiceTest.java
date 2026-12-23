package com.epam.training.trainerworkloadservice.service;

import com.epam.training.trainerworkloadservice.dto.ActionType;
import com.epam.training.trainerworkloadservice.dto.WorkloadRequest;
import com.epam.training.trainerworkloadservice.dto.WorkloadSummaryResponse;
import com.epam.training.trainerworkloadservice.entity.TrainerWorkloadEntity;
import com.epam.training.trainerworkloadservice.repository.TrainerWorkloadRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkloadServiceTest {

    @Mock
    private TrainerWorkloadRepository repository;

    @InjectMocks
    private WorkloadService workloadService;

    @Test
    void processWorkload_AddForNewTrainerMonth_CreatesNewRecord() {
        WorkloadRequest request = new WorkloadRequest(
                "John.Doe", "John", "Doe", true, LocalDate.of(2026, 11, 15), 60, ActionType.ADD);

        when(repository.findByTrainerUsernameAndTrainingYearAndTrainingMonth("John.Doe", 2026, 11))
                .thenReturn(Optional.empty());

        workloadService.processWorkload(request);

        ArgumentCaptor<TrainerWorkloadEntity> captor = ArgumentCaptor.forClass(TrainerWorkloadEntity.class);
        verify(repository).save(captor.capture());

        TrainerWorkloadEntity saved = captor.getValue();
        assertEquals("John.Doe", saved.getTrainerUsername());
        assertEquals(2026, saved.getTrainingYear());
        assertEquals(11, saved.getTrainingMonth());
        assertEquals(60, saved.getTrainingSummaryDuration());
        assertTrue(saved.isTrainerStatus());
    }

    @Test
    void processWorkload_AddToExistingMonth_AccumulatesDuration() {
        TrainerWorkloadEntity existing = entity("John.Doe", 2026, 11, 90);
        WorkloadRequest request = new WorkloadRequest(
                "John.Doe", "John", "Doe", true, LocalDate.of(2026, 11, 20), 45, ActionType.ADD);

        when(repository.findByTrainerUsernameAndTrainingYearAndTrainingMonth("John.Doe", 2026, 11))
                .thenReturn(Optional.of(existing));

        workloadService.processWorkload(request);

        assertEquals(135, existing.getTrainingSummaryDuration());
        verify(repository).save(existing);
    }

    @Test
    void processWorkload_DeleteFromExistingMonth_SubtractsAndClampsAtZero() {
        TrainerWorkloadEntity existing = entity("John.Doe", 2026, 11, 30);
        WorkloadRequest request = new WorkloadRequest(
                "John.Doe", "John", "Doe", false, LocalDate.of(2026, 11, 20), 60, ActionType.DELETE);

        when(repository.findByTrainerUsernameAndTrainingYearAndTrainingMonth("John.Doe", 2026, 11))
                .thenReturn(Optional.of(existing));

        workloadService.processWorkload(request);

        assertEquals(0, existing.getTrainingSummaryDuration());
        assertFalse(existing.isTrainerStatus());
        verify(repository).save(existing);
    }

    @Test
    void processWorkload_DeleteWhenNotFound_DoesNothing() {
        WorkloadRequest request = new WorkloadRequest(
                "John.Doe", "John", "Doe", true, LocalDate.of(2026, 11, 20), 60, ActionType.DELETE);

        when(repository.findByTrainerUsernameAndTrainingYearAndTrainingMonth("John.Doe", 2026, 11))
                .thenReturn(Optional.empty());

        workloadService.processWorkload(request);

        verify(repository, never()).save(any());
    }

    @Test
    void processWorkload_NullRequest_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> workloadService.processWorkload(null));
    }

    @Test
    void getWorkloadSummary_GroupsByYearAndMonthInOrder() {
        List<TrainerWorkloadEntity> rows = List.of(
                entity("John.Doe", 2025, 12, 60),
                entity("John.Doe", 2026, 1, 45),
                entity("John.Doe", 2026, 2, 120)
        );
        when(repository.findAllByTrainerUsernameOrderByTrainingYearAscTrainingMonthAsc("John.Doe"))
                .thenReturn(rows);

        WorkloadSummaryResponse summary = workloadService.getWorkloadSummary("John.Doe");

        assertEquals("John.Doe", summary.userName());
        assertEquals("John", summary.firstName());
        assertEquals("Doe", summary.lastName());
        assertTrue(summary.trainerStatus());
        assertEquals(2, summary.years().size());
        assertEquals(2025, summary.years().get(0).year());
        assertEquals(1, summary.years().get(0).months().size());
        assertEquals(2026, summary.years().get(1).year());
        assertEquals(2, summary.years().get(1).months().size());
        assertEquals(120, summary.years().get(1).months().get(1).trainingSummaryDuration());
    }

    @Test
    void getWorkloadSummary_NoRecords_ThrowsNoSuchElementException() {
        when(repository.findAllByTrainerUsernameOrderByTrainingYearAscTrainingMonthAsc("Missing"))
                .thenReturn(List.of());

        assertThrows(NoSuchElementException.class, () -> workloadService.getWorkloadSummary("Missing"));
    }

    @Test
    void getWorkloadSummary_BlankUsername_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> workloadService.getWorkloadSummary(" "));
    }

    private TrainerWorkloadEntity entity(String username, int year, int month, int duration) {
        TrainerWorkloadEntity e = new TrainerWorkloadEntity();
        e.setTrainerUsername(username);
        e.setTrainerFirstName("John");
        e.setTrainerLastName("Doe");
        e.setTrainerStatus(true);
        e.setTrainingYear(year);
        e.setTrainingMonth(month);
        e.setTrainingSummaryDuration(duration);
        return e;
    }
}