package com.example.taxifleet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Candidat d'attribution : journalise le classement calculé à chaque attribution,
 * le candidat retenu et d'éventuelles dérogations (choix manuel).
 */
@Entity
@Table(name = "assignment_candidates")
public class AssignmentCandidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ride_id", nullable = false)
    private Ride ride;

    @ManyToOne
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    /** Score pondéré entre 0 et 1. */
    @Column(nullable = false, precision = 6, scale = 4)
    private BigDecimal score;

    /** Rang dans le classement (1 = meilleur candidat). */
    @Column(name = "candidate_rank", nullable = false)
    private Integer candidateRank;

    /** Explication lisible des critères (affichée à l'utilisateur). */
    @Column(length = 1000)
    private String explanation;

    @Column(nullable = false)
    private boolean selected;

    /** true si l'utilisateur a choisi un candidat autre que le premier. */
    @Column(name = "override_used", nullable = false)
    private boolean overrideUsed;

    @Column(name = "override_reason", length = 300)
    private String overrideReason;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // --- Constructeurs ------------------------------------------------------

    public AssignmentCandidate() {
    }

    // --- Getters / Setters -------------------------------------------------

    public Long getId() {
        return id;
    }

    public Ride getRide() {
        return ride;
    }

    public void setRide(Ride ride) {
        this.ride = ride;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public Integer getCandidateRank() {
        return candidateRank;
    }

    public void setCandidateRank(Integer candidateRank) {
        this.candidateRank = candidateRank;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isOverrideUsed() {
        return overrideUsed;
    }

    public void setOverrideUsed(boolean overrideUsed) {
        this.overrideUsed = overrideUsed;
    }

    public String getOverrideReason() {
        return overrideReason;
    }

    public void setOverrideReason(String overrideReason) {
        this.overrideReason = overrideReason;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
