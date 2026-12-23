package com.epam.training.trainerworkloadservice.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "trainer_workload", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"trainer_username", "training_year", "training_month"})
})
public class TrainerWorkloadEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "trainer_username", nullable = false)
    private String trainerUsername;
    @Column(nullable = false)
    private String trainerFirstName;
    @Column(nullable = false)
    private String trainerLastName;
    @Column(nullable = false)
    private boolean trainerStatus;
    @Column(name = "training_year", nullable = false)
    private int trainingYear;
    @Column(name = "training_month", nullable = false)
    private int trainingMonth;
    @Column(nullable = false)
    private int trainingSummaryDuration;

    public String getTrainerUsername() {
        return trainerUsername;
    }

    public void setTrainerUsername(String trainerUsername) {
        this.trainerUsername = trainerUsername;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTrainerFirstName() {
        return trainerFirstName;
    }

    public void setTrainerFirstName(String trainerFirstName) {
        this.trainerFirstName = trainerFirstName;
    }

    public String getTrainerLastName() {
        return trainerLastName;
    }

    public void setTrainerLastName(String trainerLastName) {
        this.trainerLastName = trainerLastName;
    }

    public boolean isTrainerStatus() {
        return trainerStatus;
    }

    public void setTrainerStatus(boolean trainerStatus) {
        this.trainerStatus = trainerStatus;
    }

    public int getTrainingYear() {
        return trainingYear;
    }

    public void setTrainingYear(int trainingYear) {
        this.trainingYear = trainingYear;
    }

    public int getTrainingMonth() {
        return trainingMonth;
    }

    public void setTrainingMonth(int trainingMonth) {
        this.trainingMonth = trainingMonth;
    }

    public int getTrainingSummaryDuration() {
        return trainingSummaryDuration;
    }

    public void setTrainingSummaryDuration(int trainingSummaryDuration) {
        this.trainingSummaryDuration = trainingSummaryDuration;
    }
}
