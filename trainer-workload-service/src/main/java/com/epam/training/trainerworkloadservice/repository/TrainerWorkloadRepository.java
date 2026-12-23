package com.epam.training.trainerworkloadservice.repository;

import com.epam.training.trainerworkloadservice.entity.TrainerWorkloadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrainerWorkloadRepository extends JpaRepository<TrainerWorkloadEntity, Long> {
    Optional<TrainerWorkloadEntity> findByTrainerUsernameAndTrainingYearAndTrainingMonth(
            String trainerUsername, int trainingYear, int trainingMonth);
    List<TrainerWorkloadEntity> findAllByTrainerUsernameOrderByTrainingYearAscTrainingMonthAsc(
            String trainerUsername);
}

