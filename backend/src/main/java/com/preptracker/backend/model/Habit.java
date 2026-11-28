package com.preptracker.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/** Something a user wants to do every day, e.g. "leetcode" with a target of 3. */
@Entity
@Table(name = "habits")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Habit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String name;

    // How many ticks make the day complete (1 = a single checkbox).
    private int target;

    // Order on the page.
    private int position;

    private Instant createdAt;
}
