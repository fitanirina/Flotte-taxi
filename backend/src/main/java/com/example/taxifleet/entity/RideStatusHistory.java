package com.example.taxifleet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Une ligne de l'historique des transitions de statut d'une course. */
@Entity
@Table(name = "ride_status_history")
public class RideStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ride_id", nullable = false)
    private Ride ride;

    /** Null pour la création de la course. */
    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 20)
    private RideStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 20)
    private RideStatus newStatus;

    @Column(length = 300)
    private String note;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    /** Auteur de l'opération (trace obligatoire). */
    @ManyToOne
    @JoinColumn(name = "changed_by")
    private User changedBy;

    // --- Constructeurs ------------------------------------------------------

    public RideStatusHistory() {
    }

    public RideStatusHistory(Ride ride, RideStatus previousStatus, RideStatus newStatus,
                             String note, User changedBy) {
        this.ride = ride;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.note = note;
        this.changedBy = changedBy;
        this.changedAt = LocalDateTime.now();
    }

    // --- Getters -----------------------------------------------------------

    public Long getId() {
        return id;
    }

    public Ride getRide() {
        return ride;
    }

    public RideStatus getPreviousStatus() {
        return previousStatus;
    }

    public RideStatus getNewStatus() {
        return newStatus;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public User getChangedBy() {
        return changedBy;
    }
}
