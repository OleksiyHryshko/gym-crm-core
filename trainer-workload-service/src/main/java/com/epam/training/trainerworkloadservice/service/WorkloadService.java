package com.epam.training.trainerworkloadservice.service;

import com.epam.training.trainerworkloadservice.dto.ActionType;
import com.epam.training.trainerworkloadservice.dto.WorkloadRequest;
import com.epam.training.trainerworkloadservice.dto.WorkloadSummaryResponse;
import com.epam.training.trainerworkloadservice.dto.WorkloadSummaryResponse.MonthSummary;
import com.epam.training.trainerworkloadservice.dto.WorkloadSummaryResponse.YearSummary;
import com.epam.training.trainerworkloadservice.entity.TrainerWorkloadEntity;
import com.epam.training.trainerworkloadservice.repository.TrainerWorkloadRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class WorkloadService {

    private static final Logger log = LoggerFactory.getLogger(WorkloadService.class);

    private final TrainerWorkloadRepository repository;

    public WorkloadService(TrainerWorkloadRepository repository) {
        this.repository = repository;
    }

    public void processWorkload(WorkloadRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Workload request must not be null");
        }

        String trainerUsername = request.trainerUsername();
        int year = request.trainingDate().getYear();
        int month = request.trainingDate().getMonthValue();

        log.info("Processing {} workload for trainer '{}' ({}-{}), duration={}",
                request.actionType(), trainerUsername, year, month, request.trainingDuration());

        Optional<TrainerWorkloadEntity> existingOpt =
                repository.findByTrainerUsernameAndTrainingYearAndTrainingMonth(trainerUsername, year, month);

        if (request.actionType() == ActionType.DELETE && existingOpt.isEmpty()) {
            log.warn("No existing workload found to DELETE for trainer '{}' ({}-{})",
                    trainerUsername, year, month);
            return;
        }

        TrainerWorkloadEntity data = existingOpt.orElseGet(() -> createNewEntity(trainerUsername, year, month));
        data.setTrainerFirstName(request.trainerFirstName());
        data.setTrainerLastName(request.trainerLastName());
        data.setTrainerStatus(request.isActive());

        int updatedDuration = switch (request.actionType()) {
            case ADD -> data.getTrainingSummaryDuration() + request.trainingDuration();
            case DELETE -> Math.max(0, data.getTrainingSummaryDuration() - request.trainingDuration());
        };

        data.setTrainingSummaryDuration(updatedDuration);
        repository.save(data);

        log.debug("Updated workload for trainer '{}' ({}-{}) to {} minutes",
                trainerUsername, year, month, updatedDuration);
    }

    @Transactional(readOnly = true)
    public WorkloadSummaryResponse getWorkloadSummary(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Trainer username must not be blank");
        }

        log.info("Fetching workload summary for trainer '{}'", username);

        List<TrainerWorkloadEntity> rows =
                repository.findAllByTrainerUsernameOrderByTrainingYearAscTrainingMonthAsc(username);

        if (rows.isEmpty()) {
            log.warn("No workload records found for trainer '{}'", username);
            throw new NoSuchElementException("Workload not found for trainer: " + username);
        }

        TrainerWorkloadEntity latest = rows.getLast();

        Map<Integer, List<TrainerWorkloadEntity>> byYear = rows.stream()
                .collect(Collectors.groupingBy(
                        TrainerWorkloadEntity::getTrainingYear,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<YearSummary> years = byYear.entrySet().stream()
                .map(entry -> new YearSummary(
                        entry.getKey(),
                        entry.getValue().stream()
                                .map(r -> new MonthSummary(r.getTrainingMonth(), r.getTrainingSummaryDuration()))
                                .toList()
                ))
                .toList();

        return new WorkloadSummaryResponse(
                latest.getTrainerUsername(),
                latest.getTrainerFirstName(),
                latest.getTrainerLastName(),
                latest.isTrainerStatus(),
                years
        );
    }

    private TrainerWorkloadEntity createNewEntity(String trainerUsername, int year, int month) {
        TrainerWorkloadEntity entity = new TrainerWorkloadEntity();
        entity.setTrainerUsername(trainerUsername);
        entity.setTrainingYear(year);
        entity.setTrainingMonth(month);
        entity.setTrainingSummaryDuration(0);
        return entity;
    }
}