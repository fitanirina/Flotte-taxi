package com.example.taxifleet.mapper;

import com.example.taxifleet.dto.response.RideDetailResponse;
import com.example.taxifleet.dto.response.RideResponse;
import com.example.taxifleet.dto.response.RideStatusHistoryResponse;
import com.example.taxifleet.entity.Ride;
import com.example.taxifleet.entity.RideStatusHistory;

import java.util.List;

/** Transforme les entités Ride / RideStatusHistory en DTO de réponse. */
public final class RideMapper {

    private RideMapper() {
    }

    public static RideResponse toResponse(Ride ride) {
        return new RideResponse(
                ride.getId(),
                ride.getReference(),
                toClientSummary(ride),
                ride.getDepartureAddress(),
                ride.getDestinationAddress(),
                ride.getEstimatedDistanceKm(),
                ride.getScheduledAt(),
                ride.getPassengers(),
                ride.getEstimatedFare(),
                ride.getFinalFare(),
                ride.getSupplement(),
                ride.getDiscount(),
                ride.getCommissionAmount(),
                ride.getDriverIncome(),
                ride.getActualDistanceKm(),
                toDriverSummary(ride),
                toVehicleSummary(ride),
                ride.getStatus().name(),
                ride.getCancellationReason(),
                ride.getCreatedBy() != null ? ride.getCreatedBy().getUsername() : null,
                ride.getCreatedAt(),
                ride.getAssignedAt(),
                ride.getStartedAt(),
                ride.getFinishedAt(),
                ride.getCancelledAt(),
                ride.getRideType() != null ? ride.getRideType().name() : null,
                ride.getPaymentMethod() != null ? ride.getPaymentMethod().name() : null,
                ride.getPaymentOperator() != null ? ride.getPaymentOperator().name() : null);
    }

    public static RideDetailResponse toDetail(Ride ride, List<RideStatusHistory> history) {
        return new RideDetailResponse(
                toResponse(ride),
                history.stream().map(RideMapper::toHistoryResponse).toList());
    }

    public static RideStatusHistoryResponse toHistoryResponse(RideStatusHistory history) {
        return new RideStatusHistoryResponse(
                history.getId(),
                history.getPreviousStatus() == null ? null : history.getPreviousStatus().name(),
                history.getNewStatus().name(),
                history.getNote(),
                history.getChangedAt(),
                history.getChangedBy() != null ? history.getChangedBy().getUsername() : null);
    }

    // --- Sous-objets (jamais d'entité complète dans la réponse) ------------

    private static RideResponse.ClientSummary toClientSummary(Ride ride) {
        return ride.getClient() == null ? null : clientSummary(ride.getClient());
    }

    private static RideResponse.DriverSummary toDriverSummary(Ride ride) {
        return ride.getDriver() == null ? null : driverSummary(ride.getDriver());
    }

    private static RideResponse.VehicleSummary toVehicleSummary(Ride ride) {
        return ride.getVehicle() == null ? null : vehicleSummary(ride.getVehicle());
    }

    /** Résumé d'un chauffeur (utilisé aussi par l'attribution). */
    public static RideResponse.DriverSummary driverSummary(
            com.example.taxifleet.entity.Driver driver) {
        return new RideResponse.DriverSummary(
                driver.getId(), driver.getFirstName(), driver.getLastName(),
                driver.getPhone(), driver.getStatus().name(),
                driver.getLicenseNumber(), driver.getLicenseExpiryDate());
    }

    /** Résumé d'un véhicule (utilisé aussi par l'attribution). */
    public static RideResponse.VehicleSummary vehicleSummary(
            com.example.taxifleet.entity.Vehicle vehicle) {
        return new RideResponse.VehicleSummary(
                vehicle.getId(), vehicle.getPlateNumber(), vehicle.getBrand(),
                vehicle.getModel(), vehicle.getCapacity(), vehicle.getStatus().name());
    }

    private static RideResponse.ClientSummary clientSummary(
            com.example.taxifleet.entity.Client client) {
        return new RideResponse.ClientSummary(
                client.getId(), client.getFirstName(), client.getLastName(),
                client.getCompanyName(), client.getPhone());
    }
}
