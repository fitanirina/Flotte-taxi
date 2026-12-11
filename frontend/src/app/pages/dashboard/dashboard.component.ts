import { HttpClient } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { BaseChartDirective } from 'ng2-charts';
import { AuthService } from '../../core/auth.service';
import {
  ActivityResponse,
  AvailabilityResponse,
  FleetResponse,
  RevenueResponse,
} from '../../core/models';

/** Libellés français des statuts de course. */
const STATUS_LABELS: Record<string, string> = {
  EN_ATTENTE: 'En attente',
  ASSIGNEE: 'Assignée',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
  ANNULEE: 'Annulée',
};

/** Couleurs des statuts dans le graphique en anneau. */
const STATUS_COLORS: string[] = [
  '#ff9800',
  '#2196f3',
  '#00bcd4',
  '#4caf50',
  '#f44336',
];

/**
 * Tableau de bord : indicateurs clés (CA, courses, annulations,
 * taux d'utilisation), graphiques et disponibilités en temps réel.
 * Les statistiques ne sont chargées que pour ADMIN/MANAGER.
 */
@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css',
  imports: [MatCardModule, MatIconModule, MatProgressBarModule, BaseChartDirective],
})
export class DashboardComponent implements OnInit {
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  revenue = signal<RevenueResponse | null>(null);
  activity = signal<ActivityResponse | null>(null);
  fleet = signal<FleetResponse | null>(null);
  availability = signal<AvailabilityResponse | null>(null);
  loadingStats = signal(false);
  statsDenied = signal(false);

  /** Seuls ADMIN et MANAGER ont accès aux endpoints /statistics. */
  canSeeStats = computed(() => this.auth.hasAnyRole(['ADMIN', 'MANAGER']));

  // === Indicateurs clés ====================================================

  /** CA total formaté en Ariary. */
  totalRevenueLabel = computed(() => this.formatMga(this.revenue()?.totalRevenue));

  /** Nombre de courses terminées. */
  completedCount = computed(() => this.revenue()?.rideCount ?? 0);

  /** Taux d'annulation en %. */
  cancellationLabel = computed(() => {
    const rate = this.activity()?.cancellationRate;
    return rate === undefined ? '—' : `${rate.toFixed(1)} %`;
  });

  /** Taux d'utilisation de la flotte en %. */
  utilizationLabel = computed(() => {
    const rate = this.fleet()?.utilizationRate;
    return rate === undefined ? '—' : `${rate.toFixed(1)} %`;
  });

  // === Graphiques ==========================================================

  /** Barres : CA et nombre de courses par jour. */
  dailyChart = computed(() => {
    const daily = this.revenue()?.daily ?? [];
    return {
      labels: daily.map((d) => d.day),
      datasets: [
        {
          label: 'CA (MGA)',
          data: daily.map((d) => d.revenue),
          backgroundColor: '#3f51b5',
          yAxisID: 'y',
        },
        {
          label: 'Courses',
          data: daily.map((d) => d.rides),
          backgroundColor: '#ff9800',
          yAxisID: 'y1',
        },
      ],
    };
  });

  dailyOptions = {
    responsive: true,
    maintainAspectRatio: false,
    scales: {
      y: { beginAtZero: true, position: 'left' as const },
      y1: {
        beginAtZero: true,
        position: 'right' as const,
        grid: { drawOnChartArea: false },
      },
    },
  };

  /** Anneau : répartition des courses par statut. */
  statusChart = computed(() => {
    const rows = this.activity()?.ridesByStatus ?? [];
    return {
      labels: rows.map((r) => STATUS_LABELS[r.status] ?? r.status),
      datasets: [
        {
          data: rows.map((r) => r.count),
          backgroundColor: STATUS_COLORS,
        },
      ],
    };
  });

  /** Barres horizontales : top 5 des chauffeurs par chiffre d'affaires. */
  topDriversChart = computed(() => {
    const drivers = [...(this.revenue()?.byDriver ?? [])]
      .sort((a, b) => b.revenue - a.revenue)
      .slice(0, 5);
    return {
      labels: drivers.map((d) => d.label),
      datasets: [
        {
          label: 'CA (MGA)',
          data: drivers.map((d) => d.revenue),
          backgroundColor: '#4caf50',
        },
      ],
    };
  });

  topDriversOptions = {
    indexAxis: 'y' as const,
    responsive: true,
    maintainAspectRatio: false,
    scales: { x: { beginAtZero: true } },
  };

  // === Listes ===============================================================

  /** Chauffeurs disponibles (les 6 premiers). */
  availableDrivers = computed(
    () =>
      this.availability()
        ?.drivers.filter((d) => d.status === 'DISPONIBLE')
        .slice(0, 6) ?? [],
  );

  /** Véhicules disponibles (les 6 premiers). */
  availableVehicles = computed(
    () =>
      this.availability()
        ?.vehicles.filter((v) => v.status === 'DISPONIBLE')
        .slice(0, 6) ?? [],
  );

  ngOnInit(): void {
    // Disponibilité : tous les rôles
    this.http
      .get<AvailabilityResponse>('/api/v1/fleet/availability')
      .subscribe((res) => this.availability.set(res));

    // Statistiques : ADMIN / MANAGER uniquement
    if (!this.canSeeStats()) {
      this.statsDenied.set(true);
      return;
    }
    this.loadingStats.set(true);
    this.http.get<ActivityResponse>('/api/v1/statistics/activity').subscribe({
      next: (res) => this.activity.set(res),
      error: () => this.loadingStats.set(false),
    });
    this.http.get<FleetResponse>('/api/v1/statistics/fleet').subscribe({
      next: (res) => this.fleet.set(res),
      error: () => this.loadingStats.set(false),
    });
    this.http.get<RevenueResponse>('/api/v1/statistics/revenue').subscribe({
      next: (res) => this.revenue.set(res),
      complete: () => this.loadingStats.set(false),
      error: () => this.loadingStats.set(false),
    });
  }

  /** Formate un montant en Ariary (MGA). */
  formatMga(value: number | null | undefined): string {
    if (value === null || value === undefined) {
      return '—';
    }
    return `${new Intl.NumberFormat('fr-FR').format(value)} Ar`;
  }

  /** Formate une date ISO en date/heure FR. */
  formatDateTime(iso: string | null): string {
    if (!iso) {
      return '—';
    }
    return new Date(iso).toLocaleString('fr-FR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  /** Libellé français d'un statut. */
  statusLabel(status: string): string {
    return STATUS_LABELS[status] ?? status;
  }
}
