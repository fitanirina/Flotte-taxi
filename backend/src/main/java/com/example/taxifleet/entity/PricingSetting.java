package com.example.taxifleet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Grille tarifaire (ligne unique, id = 1) : frais de prise en charge,
 * prix au kilomètre, tarif minimum et supplément aéroport.
 * Configurable par l'ADMIN ; utilisée pour estimer une course.
 */
@Entity
@Table(name = "pricing_settings")
public class PricingSetting {

    /** Identifiant fixe : il n'existe qu'une seule ligne. */
    public static final Long SINGLETON_ID = 1L;

    @Id
    private Long id = SINGLETON_ID;

    /** Frais de prise en charge (Ar). */
    @Column(name = "base_fare", nullable = false, precision = 19, scale = 2)
    private BigDecimal baseFare = BigDecimal.ZERO;

    /** Prix au kilomètre (Ar). */
    @Column(name = "price_per_km", nullable = false, precision = 19, scale = 2)
    private BigDecimal pricePerKm = BigDecimal.ZERO;

    /** Tarif minimum par course (Ar). */
    @Column(name = "minimum_fare", nullable = false, precision = 19, scale = 2)
    private BigDecimal minimumFare = BigDecimal.ZERO;

    /** Supplément transfert aéroport (Ar). */
    @Column(name = "airport_surcharge", nullable = false, precision = 19, scale = 2)
    private BigDecimal airportSurcharge = BigDecimal.ZERO;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // --- Getters / Setters -------------------------------------------------

    public Long getId() {
        return id;
    }

    public BigDecimal getBaseFare() {
        return baseFare;
    }

    public void setBaseFare(BigDecimal baseFare) {
        this.baseFare = baseFare;
    }

    public BigDecimal getPricePerKm() {
        return pricePerKm;
    }

    public void setPricePerKm(BigDecimal pricePerKm) {
        this.pricePerKm = pricePerKm;
    }

    public BigDecimal getMinimumFare() {
        return minimumFare;
    }

    public void setMinimumFare(BigDecimal minimumFare) {
        this.minimumFare = minimumFare;
    }

    public BigDecimal getAirportSurcharge() {
        return airportSurcharge;
    }

    public void setAirportSurcharge(BigDecimal airportSurcharge) {
        this.airportSurcharge = airportSurcharge;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
