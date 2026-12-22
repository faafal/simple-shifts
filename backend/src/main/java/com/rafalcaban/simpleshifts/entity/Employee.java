package com.rafalcaban.simpleshifts.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter
@Entity
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String displayName;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Employee() {
    }

    public Employee(String firstName, String lastName) {
        this(firstName, lastName, firstName + " " + lastName);
    }

    public Employee(String firstName, String lastName, String displayName) {
        this.firstName = requireNotBlank(firstName, "First name");
        this.lastName = requireNotBlank(lastName, "Last name");
        this.displayName = requireNotBlank(displayName, "Display name");
    }

    private static String requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }
}
