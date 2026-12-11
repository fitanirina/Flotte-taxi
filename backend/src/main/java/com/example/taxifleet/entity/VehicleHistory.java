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

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Historique des changements de statut et de kilométrage d'un véhicule.
 * Chaque écriture est tracée (auteur + date).
 */
@Entity
@Table(name = "vehicle_history")
public class VehicleHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 20)
    private VehicleStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 20)
    private VehicleStatus newStatus;

    /** Kilométrage au moment du changement. */
    @Column(precision = 12, scale = 2)
    private BigDecimal mileage;

    @Column(length = 300)
    private String note;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    /** Nom d'utilisateur de l'auteur du changement. */
    @Column(name = "changed_by", length = 50)
    private String changedBy;

    // --- Constructeurs ------------------------------------------------------

    public VehicleHistory() {
    }

    public VehicleHistory(Vehicle vehicle, VehicleStatus previousStatus, VehicleStatus newStatus,
                          BigDecimal mileage, String note, String changedBy) {
        this.vehicle = vehicle;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.mileage = mileage;
        this.note = note;
        this.changedBy = changedBy;
        this.changedAt = LocalDateTime.now();
    }

    // --- Getters / Setters -------------------------------------------------

    public Long getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public VehicleStatus getPreviousStatus() {
        return previousStatus;
    }

    public VehicleStatus getNewStatus() {
        return newStatus;
    }

    public BigDecimal getMileage() {
        return mileage;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public String getChangedBy() {
        return changedBy;
    }
}
