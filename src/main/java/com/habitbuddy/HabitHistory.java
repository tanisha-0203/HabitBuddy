package com.habitbuddy;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "habit_history")
public class HabitHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "habit_id")
    private Habit habit;

    @Column(name = "entry_date")
    private LocalDate entryDate;

    private boolean completed;

    public HabitHistory() {
    }

    public HabitHistory(Habit habit, LocalDate date, boolean completed) {
        this.habit = habit;
        this.entryDate = date;
        this.completed = completed;
    }

    public int getId() {
        return id;
    }

    public Habit getHabit() {
        return habit;
    }

    public LocalDate getDate() {
        return entryDate;
    }

    public boolean isCompleted() {
        return completed;
    }
}