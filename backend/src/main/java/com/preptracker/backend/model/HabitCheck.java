package com.preptracker.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/** How many times a habit was ticked on one day. */
@Entity
@Table(name = "habit_checks", uniqueConstraints = @UniqueConstraint(columnNames = {"habitId", "day"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HabitCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long habitId;
    private LocalDate day;
    private int count;
}
