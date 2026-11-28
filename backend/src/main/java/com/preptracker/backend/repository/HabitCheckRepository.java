package com.preptracker.backend.repository;

import com.preptracker.backend.model.HabitCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface HabitCheckRepository extends JpaRepository<HabitCheck, Long> {

    List<HabitCheck> findByHabitIdInAndDayBetween(Collection<Long> habitIds, LocalDate from, LocalDate to);

    Optional<HabitCheck> findByHabitIdAndDay(Long habitId, LocalDate day);

    void deleteByHabitId(Long habitId);
}
