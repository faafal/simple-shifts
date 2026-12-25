package com.rafalcaban.simpleshifts.entity;

import com.rafalcaban.simpleshifts.validation.ValidationMessages;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Entity
@Table(
        check = @CheckConstraint(
                name = "shift_valid_time_range",
                constraint = "ends_at > starts_at"),
        indexes = @Index(
                name = "idx_shift_employee_starts_at",
                columnList = "employee_id, starts_at"))
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "ends_at", nullable = false)
    private LocalDateTime endsAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Shift() {
    }

    public Shift(Employee employee, LocalDateTime startsAt, LocalDateTime endsAt) {
        requireValid(employee, startsAt, endsAt);
        this.employee = employee;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }

    public void update(Employee employee, LocalDateTime startsAt, LocalDateTime endsAt) {
        requireValid(employee, startsAt, endsAt);
        this.employee = employee;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }

    private static void requireValid(Employee employee, LocalDateTime startsAt, LocalDateTime endsAt) {
        Objects.requireNonNull(employee, ValidationMessages.EMPLOYEE_NULL);
        Objects.requireNonNull(startsAt, ValidationMessages.STARTS_AT_NULL);
        Objects.requireNonNull(endsAt, ValidationMessages.ENDS_AT_NULL);

        if (!startsAt.isBefore(endsAt)) {
            throw new IllegalArgumentException(ValidationMessages.INVALID_TIME_RANGE);
        }
    }
}
