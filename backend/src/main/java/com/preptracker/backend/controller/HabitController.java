package com.preptracker.backend.controller;

import com.preptracker.backend.model.Habit;
import com.preptracker.backend.model.HabitCheck;
import com.preptracker.backend.repository.HabitCheckRepository;
import com.preptracker.backend.repository.HabitRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Daily habits and their ticks, per user (the auth check only lets users reach their own id). */
@RestController
@RequestMapping("/api/v1/users/{id}/habits")
public class HabitController {

    // What a new account starts with; each can be deleted.
    private static final List<Map.Entry<String, Integer>> DEFAULTS = List.of(
            Map.entry("skill", 1),
            Map.entry("codeforces", 2),
            Map.entry("leetcode", 3),
            Map.entry("project", 1),
            Map.entry("system design", 2));

    private final HabitRepository habits;
    private final HabitCheckRepository checks;

    public HabitController(HabitRepository habits, HabitCheckRepository checks) {
        this.habits = habits;
        this.checks = checks;
    }

    public record NewHabit(String name, Integer target) {}
    public record Tick(Integer count) {}

    /** Habits plus their ticks between from and to (inclusive, at most ~3 months). */
    @GetMapping
    public ResponseEntity<?> list(@PathVariable Long id, @RequestParam LocalDate from, @RequestParam LocalDate to) {
        if (to.isBefore(from) || ChronoUnit.DAYS.between(from, to) > 100) {
            return ResponseEntity.badRequest().body(Map.of("error", "Pick a range of up to 100 days."));
        }
        if (!habits.existsByUserId(id)) {
            int pos = 0;
            for (Map.Entry<String, Integer> d : DEFAULTS) {
                habits.save(Habit.builder().userId(id).name(d.getKey()).target(d.getValue()).position(pos++).createdAt(Instant.now()).build());
            }
        }
        List<Habit> list = habits.findByUserIdOrderByPositionAscIdAsc(id);
        List<Long> ids = list.stream().map(Habit::getId).toList();
        List<Map<String, Object>> ticks = new ArrayList<>();
        if (!ids.isEmpty()) {
            for (HabitCheck c : checks.findByHabitIdInAndDayBetween(ids, from, to)) {
                ticks.add(Map.of("habitId", c.getHabitId(), "day", c.getDay().toString(), "count", c.getCount()));
            }
        }
        return ResponseEntity.ok(Map.of("habits", list, "checks", ticks));
    }

    @PostMapping
    public ResponseEntity<?> add(@PathVariable Long id, @RequestBody NewHabit body) {
        String name = body.name() == null ? "" : body.name().trim();
        if (name.isEmpty() || name.length() > 40) return ResponseEntity.badRequest().body(Map.of("error", "Give the habit a name (up to 40 characters)."));
        int target = body.target() == null ? 1 : body.target();
        if (target < 1 || target > 20) return ResponseEntity.badRequest().body(Map.of("error", "Daily target must be 1 to 20."));
        int position = habits.findByUserIdOrderByPositionAscIdAsc(id).stream().mapToInt(Habit::getPosition).max().orElse(-1) + 1;
        return ResponseEntity.ok(habits.save(Habit.builder().userId(id).name(name).target(target).position(position).createdAt(Instant.now()).build()));
    }

    @Transactional
    @DeleteMapping("/{habitId}")
    public ResponseEntity<?> delete(@PathVariable Long id, @PathVariable Long habitId) {
        Optional<Habit> habit = habits.findById(habitId).filter(h -> h.getUserId().equals(id));
        if (habit.isEmpty()) return ResponseEntity.notFound().build();
        checks.deleteByHabitId(habitId);
        habits.delete(habit.get());
        return ResponseEntity.ok(Map.of("deleted", habitId));
    }

    /** Sets how many times the habit is ticked on that day (0 clears it). */
    @PutMapping("/{habitId}/days/{day}")
    public ResponseEntity<?> tick(@PathVariable Long id, @PathVariable Long habitId, @PathVariable LocalDate day, @RequestBody Tick body) {
        Optional<Habit> habit = habits.findById(habitId).filter(h -> h.getUserId().equals(id));
        if (habit.isEmpty()) return ResponseEntity.notFound().build();
        if (day.isAfter(LocalDate.now().plusDays(1))) return ResponseEntity.badRequest().body(Map.of("error", "Can't tick future days."));
        int count = Math.max(0, Math.min(habit.get().getTarget(), body.count() == null ? 0 : body.count()));
        Optional<HabitCheck> existing = checks.findByHabitIdAndDay(habitId, day);
        if (count == 0) {
            existing.ifPresent(checks::delete);
        } else {
            HabitCheck c = existing.orElseGet(() -> HabitCheck.builder().habitId(habitId).day(day).build());
            c.setCount(count);
            checks.save(c);
        }
        return ResponseEntity.ok(Map.of("habitId", habitId, "day", day.toString(), "count", count));
    }
}
