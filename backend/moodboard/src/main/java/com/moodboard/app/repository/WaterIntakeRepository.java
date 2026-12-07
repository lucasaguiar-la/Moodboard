package com.moodboard.app.repository;

import com.moodboard.app.model.WaterIntake;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WaterIntakeRepository extends JpaRepository<WaterIntake, Long> {

    Optional<WaterIntake> findByUser_IdAndDate(int userId, LocalDate date);

    List<WaterIntake> findByUser_IdOrderByDateDesc(int userId);

    List<WaterIntake> findByUser_IdAndDateBetweenOrderByDateAsc(int userId, LocalDate start, LocalDate end);
}
