package com.rafalcaban.simpleshifts.entity;

import com.rafalcaban.simpleshifts.validation.ValidationMessages;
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

    private static final String ANONYMIZED_FIRST_NAME = "Deleted";
    private static final String ANONYMIZED_LAST_NAME = "Employee";
    private static final String ANONYMIZED_DISPLAY_NAME = "Deleted employee";

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String displayName;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant anonymizedAt;

    protected Employee() {
    }

    public Employee(String firstName, String lastName) {
        this(firstName, lastName, firstName + " " + lastName);
    }

    public Employee(String firstName, String lastName, String displayName) {
        this.firstName = requireNotBlank(firstName, ValidationMessages.FIRST_NAME_BLANK);
        this.lastName = requireNotBlank(lastName, ValidationMessages.LAST_NAME_BLANK);
        this.displayName = requireNotBlank(displayName, ValidationMessages.DISPLAY_NAME_BLANK);
    }

    public void update(String firstName, String lastName, String displayName) {
        this.firstName = requireNotBlank(firstName, ValidationMessages.FIRST_NAME_BLANK);
        this.lastName = requireNotBlank(lastName, ValidationMessages.LAST_NAME_BLANK);
        this.displayName = displayName == null
                ? this.firstName + " " + this.lastName
                : requireNotBlank(displayName, ValidationMessages.DISPLAY_NAME_BLANK);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    /**
     * Replaces the personal data with neutral values and deactivates the employee. This cannot be undone.
     *
     * @param anonymizedAt moment of the anonymization
     */
    public void anonymize(Instant anonymizedAt) {
        this.firstName = ANONYMIZED_FIRST_NAME;
        this.lastName = ANONYMIZED_LAST_NAME;
        this.displayName = ANONYMIZED_DISPLAY_NAME;
        this.anonymizedAt = anonymizedAt;
        deactivate();
    }

    private static String requireNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
