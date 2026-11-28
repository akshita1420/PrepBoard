package com.preptracker.backend.repository;

import com.preptracker.backend.model.Habit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HabitRepository extends JpaRepository<Habit, Long> {

    List<Habit> findByUserIdOrderByPositionAscIdAsc(Long userId);

    boolean existsByUserId(Long userId);
}
