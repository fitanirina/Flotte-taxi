package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.response.ActivityResponse;
import com.example.taxifleet.dto.response.CommissionReportResponse;
import com.example.taxifleet.dto.response.ProfitabilityResponse;
import com.example.taxifleet.dto.response.FleetResponse;
import com.example.taxifleet.dto.response.RevenueResponse;
import com.example.taxifleet.entity.DriverStatus;
import com.example.taxifleet.entity.RideStatus;
import com.example.taxifleet.entity.VehicleStatus;
import com.example.taxifleet.repository.DriverRepository;
import com.example.taxifleet.repository.ExpenseRepository;
import com.example.taxifleet.repository.RideRepository;
import com.example.taxifleet.repository.VehicleRepository;
import com.example.taxifleet.service.StatisticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Agrégations calculées côté serveur (jamais par Angular).
 * Période bornée par from/to ; si absent, sur toute l'historique.
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    /** Bornes par défaut quand la période n'est pas précisée. */
    private static final LocalDateTime MIN_DATE = LocalDateTime.of(1970, 1, 1, 0, 0);
    private static final LocalDateTime MAX_DATE = LocalDateTime.of(2999, 12, 31, 23, 59);

    private final RideRepository rideRepository;
    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final ExpenseRepository expenseRepository;

    public StatisticsServiceImpl(RideRepository rideRepository,
                                DriverRepository driverRepository,
                                VehicleRepository vehicleRepository,
                                ExpenseRepository expenseRepository) {
        this.rideRepository = rideRepository;
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
        this.expenseRepository = expenseRepository;
    }

    // --- Revenus -----------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public RevenueResponse revenue(LocalDateTime from, LocalDateTime to, Long driverId, Long vehicleId) {
        LocalDateTime start = from != null ? from : MIN_DATE;
        LocalDateTime end = to != null ? to : MAX_DATE;

        // Une seule requête : on agrège ensuite en Java (simple et portable)
        List<Object[]> rows = rideRepository.finishedRideRows(RideStatus.TERMINEE, start, end);

        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalCommission = BigDecimal.ZERO;
        BigDecimal totalDriverIncome = BigDecimal.ZERO;
        long count = 0;

        Map<Long, BreakdownAcc> byDriver = new LinkedHashMap<>();
        Map<Long, BreakdownAcc> byVehicle = new LinkedHashMap<>();
        Map<LocalDate, DailyAcc> daily = new LinkedHashMap<>();

        for (Object[] row : rows) {
            LocalDateTime finishedAt = (LocalDateTime) row[0];
            BigDecimal fare = (BigDecimal) row[1];
            BigDecimal commission = (BigDecimal) row[2];
            BigDecimal income = (BigDecimal) row[3];
            Long drvId = (Long) row[4];
            String drvName = (Long) row[4] != null ? row[5] + " " + row[6] : null;
            Long vehId = (Long) row[7];
            String plate = (String) row[8];

            // Filtres facultatifs par chauffeur / véhicule
            if (driverId != null && !driverId.equals(drvId)) {
                continue;
            }
            if (vehicleId != null && !vehicleId.equals(vehId)) {
                continue;
            }

            count++;
            totalRevenue = totalRevenue.add(nz(fare));
            totalCommission = totalCommission.add(nz(commission));
            totalDriverIncome = totalDriverIncome.add(nz(income));

            if (drvId != null) {
                byDriver.computeIfAbsent(drvId, k -> new BreakdownAcc(drvId, drvName))
                        .add(nz(fare), nz(commission), nz(income));
            }
            if (vehId != null) {
                byVehicle.computeIfAbsent(vehId, k -> new BreakdownAcc(vehId, plate))
                        .add(nz(fare), nz(commission), nz(income));
            }
            daily.computeIfAbsent(finishedAt.toLocalDate(), k -> new DailyAcc())
                    .add(nz(fare));
        }

        BigDecimal average = count > 0
                ? totalRevenue.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new RevenueResponse(
                totalRevenue,
                totalCommission,
                totalDriverIncome,
                count,
                average,
                toBreakdownList(byDriver),
                toBreakdownList(byVehicle),
                toDailyList(daily));
    }

    // --- Activité ----------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public ActivityResponse activity(LocalDateTime from, LocalDateTime to) {
        LocalDateTime start = from != null ? from : MIN_DATE;
        LocalDateTime end = to != null ? to : MAX_DATE;

        // Répartition par statut (tous les statuts présents, même à 0)
        Map<RideStatus, Long> statusCounts = new LinkedHashMap<>();
        for (RideStatus status : RideStatus.values()) {
            statusCounts.put(status, 0L);
        }
        for (Object[] row : rideRepository.countRidesByStatusBetween(start, end)) {
            statusCounts.put((RideStatus) row[0], (Long) row[1]);
        }
        List<ActivityResponse.StatusCount> ridesByStatus = statusCounts.entrySet().stream()
                .map(entry -> new ActivityResponse.StatusCount(entry.getKey().name(), entry.getValue()))
                .toList();

        // Chauffeurs par volume de courses (du plus actif au moins actif)
        List<ActivityResponse.DriverActivity> ridesByDriver = new ArrayList<>();
        for (Object[] row : rideRepository.countRidesByDriverBetween(start, end)) {
            ridesByDriver.add(new ActivityResponse.DriverActivity(
                    (Long) row[0], row[1] + " " + row[2], (Long) row[3]));
        }
        ActivityResponse.DriverActivity mostActive = ridesByDriver.isEmpty()
                ? null : ridesByDriver.get(0);

        // Taux d'annulation = annulées / total des courses de la période
        long total = rideRepository.countRidesBetween(start, end);
        long cancelled = rideRepository.countRidesWithStatusBetween(RideStatus.ANNULEE, start, end);
        BigDecimal cancellationRate = total > 0
                ? BigDecimal.valueOf(cancelled).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Distances (courses terminées avec distance réelle mesurée)
        BigDecimal totalDistance = BigDecimal.ZERO;
        long distanceCount = 0;
        List<Object[]> distanceRows = rideRepository.distanceTotalsBetween(start, end);
        if (!distanceRows.isEmpty()) {
            totalDistance = nz((BigDecimal) distanceRows.get(0)[0]);
            distanceCount = (Long) distanceRows.get(0)[1];
        }
        BigDecimal averageDistance = distanceCount > 0
                ? totalDistance.divide(BigDecimal.valueOf(distanceCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Répartition actuelle des chauffeurs (indépendant de la période)
        List<ActivityResponse.StatusCount> driversByStatus = new ArrayList<>();
        for (Object[] row : driverRepository.countByStatus()) {
            driversByStatus.add(new ActivityResponse.StatusCount(
                    ((DriverStatus) row[0]).name(), (Long) row[1]));
        }
        driversByStatus.sort(Comparator.comparingInt(
                status -> ordinalOfDriverStatus(status.status())));

        return new ActivityResponse(
                total,
                ridesByStatus,
                ridesByDriver,
                mostActive,
                cancellationRate,
                totalDistance,
                averageDistance,
                driversByStatus);
    }

    // --- Flotte ------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public FleetResponse fleet(LocalDateTime from, LocalDateTime to) {
        LocalDateTime start = from != null ? from : MIN_DATE;
        LocalDateTime end = to != null ? to : MAX_DATE;

        List<ActivityResponse.StatusCount> driversByStatus = new ArrayList<>();
        for (Object[] row : driverRepository.countByStatus()) {
            driversByStatus.add(new ActivityResponse.StatusCount(
                    ((DriverStatus) row[0]).name(), (Long) row[1]));
        }
        driversByStatus.sort(Comparator.comparingInt(
                status -> ordinalOfDriverStatus(status.status())));

        List<ActivityResponse.StatusCount> vehiclesByStatus = new ArrayList<>();
        for (Object[] row : vehicleRepository.countByStatus()) {
            vehiclesByStatus.add(new ActivityResponse.StatusCount(
                    ((VehicleStatus) row[0]).name(), (Long) row[1]));
        }
        vehiclesByStatus.sort(Comparator.comparingInt(
                status -> ordinalOfVehicleStatus(status.status())));

        long totalDrivers = driverRepository.count();
        long activeDrivers = driverRepository.countByArchivedFalse();
        long totalVehicles = vehicleRepository.count();
        long activeVehicles = vehicleRepository.countByArchivedFalse();
        long usedInPeriod = rideRepository.countDistinctVehiclesBetween(start, end);

        // Taux d'utilisation = véhicules ayant servi / véhicules en service
        BigDecimal utilizationRate = activeVehicles > 0
                ? BigDecimal.valueOf(usedInPeriod)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(activeVehicles), 1, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new FleetResponse(
                driversByStatus,
                vehiclesByStatus,
                totalDrivers,
                activeDrivers,
                totalVehicles,
                activeVehicles,
                usedInPeriod,
                utilizationRate);
    }

    // --- Utilitaires -------------------------------------------------------

    private BigDecimal nz(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private List<RevenueResponse.Breakdown> toBreakdownList(Map<Long, BreakdownAcc> map) {
        return map.values().stream()
                .sorted(Comparator.comparing((BreakdownAcc acc) -> acc.revenue).reversed())
                .map(acc -> new RevenueResponse.Breakdown(
                        acc.id, acc.label, acc.count, acc.revenue, acc.commission, acc.income))
                .toList();
    }

    private List<RevenueResponse.DailyRevenue> toDailyList(Map<LocalDate, DailyAcc> map) {
        return map.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new RevenueResponse.DailyRevenue(
                        entry.getKey(), entry.getValue().count, entry.getValue().revenue))
                .toList();
    }

    private int ordinalOfDriverStatus(String status) {
        try {
            return DriverStatus.valueOf(status).ordinal();
        } catch (IllegalArgumentException ex) {
            return Integer.MAX_VALUE;
        }
    }

    private int ordinalOfVehicleStatus(String status) {
        try {
            return VehicleStatus.valueOf(status).ordinal();
        } catch (IllegalArgumentException ex) {
            return Integer.MAX_VALUE;
        }
    }

    /** Accumulateur d'agrégation (caisse par chauffeur ou véhicule). */
    private static final class BreakdownAcc {
        private final Long id;
        private final String label;
        private long count;
        private BigDecimal revenue = BigDecimal.ZERO;
        private BigDecimal commission = BigDecimal.ZERO;
        private BigDecimal income = BigDecimal.ZERO;

        private BreakdownAcc(Long id, String label) {
            this.id = id;
            this.label = label;
        }

        private void add(BigDecimal fare, BigDecimal comm, BigDecimal inc) {
            count++;
            revenue = revenue.add(fare);
            commission = commission.add(comm);
            income = income.add(inc);
        }
    }

    /** Accumulateur quotidien. */
    private static final class DailyAcc {
        private long count;
        private BigDecimal revenue = BigDecimal.ZERO;

        private void add(BigDecimal fare) {
            count++;
            revenue = revenue.add(fare);
        }
    }

    // --- Commissions --------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public CommissionReportResponse commissions(LocalDateTime from, LocalDateTime to) {
        LocalDateTime start = from != null ? from : MIN_DATE;
        LocalDateTime end = to != null ? to : MAX_DATE;

        List<Object[]> rows = rideRepository.finishedRideRows(RideStatus.TERMINEE, start, end);

        BigDecimal total = BigDecimal.ZERO;
        long count = 0;
        Map<Long, CommAcc> byDriver = new LinkedHashMap<>();
        Map<String, CommAcc> byMonth = new LinkedHashMap<>();

        for (Object[] row : rows) {
            LocalDateTime finishedAt = (LocalDateTime) row[0];
            BigDecimal commission = nz(row[2] != null ? (BigDecimal) row[2] : BigDecimal.ZERO);
            Long drvId = (Long) row[4];
            String drvName = drvId != null ? row[5] + " " + row[6] : "Non assignée";

            total = total.add(commission);
            count++;

            if (drvId != null) {
                byDriver.computeIfAbsent(drvId, k -> new CommAcc(drvId, drvName))
                        .add(commission);
            }
            String month = java.time.YearMonth.from(finishedAt).toString();
            byMonth.computeIfAbsent(month, k -> new CommAcc(null, month)).add(commission);
        }

        List<CommissionReportResponse.Breakdown> driverList = byDriver.values().stream()
                .sorted((a, b) -> b.commission.compareTo(a.commission))
                .map(a -> new CommissionReportResponse.Breakdown(a.id, a.label, a.rideCount, a.commission))
                .toList();
        List<CommissionReportResponse.Monthly> monthList = byMonth.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new CommissionReportResponse.Monthly(e.getKey(),
                        e.getValue().rideCount, e.getValue().commission))
                .toList();

        return new CommissionReportResponse(total, count, driverList, monthList);
    }

    /** Accumulateur de commissions. */
    private static final class CommAcc {
        private final Long id;
        private final String label;
        private long rideCount;
        private BigDecimal commission = BigDecimal.ZERO;

        private CommAcc(Long id, String label) {
            this.id = id;
            this.label = label;
        }

        private void add(BigDecimal value) {
            rideCount++;
            commission = commission.add(value);
        }
    }

    // --- Rentabilité --------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public ProfitabilityResponse profitability(LocalDateTime from, LocalDateTime to) {
        LocalDateTime start = from != null ? from : MIN_DATE;
        LocalDateTime end = to != null ? to : MAX_DATE;
        LocalDate dateStart = start.toLocalDate();
        LocalDate dateEnd = end.toLocalDate();

        // Recettes des courses terminées, par véhicule
        List<Object[]> rows = rideRepository.finishedRideRows(RideStatus.TERMINEE, start, end);
        Map<Long, ProfitAcc> byVehicle = new LinkedHashMap<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        long rideCount = 0;

        for (Object[] row : rows) {
            BigDecimal fare = nz(row[1] != null ? (BigDecimal) row[1] : BigDecimal.ZERO);
            Long vehId = (Long) row[7];
            String label = vehId != null ? (String) row[8] : "Non assigné";
            totalRevenue = totalRevenue.add(fare);
            rideCount++;
            if (vehId != null) {
                byVehicle.computeIfAbsent(vehId, k -> new ProfitAcc(vehId, label)).addRevenue(fare);
            }
        }

        // Dépenses de la période (par véhicule + total avec les générales)
        BigDecimal totalExpenses = BigDecimal.ZERO;
        for (var expense : expenseRepository.findByExpenseDateBetween(dateStart, dateEnd)) {
            totalExpenses = totalExpenses.add(expense.getAmount());
            if (expense.getVehicle() != null) {
                byVehicle.computeIfAbsent(expense.getVehicle().getId(),
                                k -> new ProfitAcc(expense.getVehicle().getId(),
                                        expense.getVehicle().getPlateNumber()))
                        .addExpense(expense.getAmount());
            }
        }

        List<ProfitabilityResponse.VehicleProfit> list = byVehicle.values().stream()
                .map(a -> new ProfitabilityResponse.VehicleProfit(
                        a.id, a.label, a.rideCount, a.revenue, a.expenses,
                        a.revenue.subtract(a.expenses)))
                .sorted((a, b) -> b.profit().compareTo(a.profit()))
                .toList();

        return new ProfitabilityResponse(
                totalRevenue,
                totalExpenses,
                totalRevenue.subtract(totalExpenses),
                rideCount,
                list);
    }

    /** Accumulateur de rentabilité par véhicule. */
    private static final class ProfitAcc {
        private final Long id;
        private final String label;
        private long rideCount;
        private BigDecimal revenue = BigDecimal.ZERO;
        private BigDecimal expenses = BigDecimal.ZERO;

        private ProfitAcc(Long id, String label) {
            this.id = id;
            this.label = label;
        }

        private void addRevenue(BigDecimal value) {
            rideCount++;
            revenue = revenue.add(value);
        }

        private void addExpense(BigDecimal value) {
            expenses = expenses.add(value);
        }
    }
}
