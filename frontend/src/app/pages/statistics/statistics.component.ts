import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { BaseChartDirective } from 'ng2-charts';
import {
  ActivityResponse,
  FleetResponse,
  RevenueResponse,
  CommissionReportResponse,
  ProfitabilityResponse,
} from '../../core/models';
import { RIDE_STATUS_LABELS, formatMga } from '../../core/labels';

/**
 * Écran « Statistiques » : CA et revenus, activité, flotte —
 * avec filtre de période (du/au) et ventilation par chauffeur.
 */
@Component({
  selector: 'app-statistics',
  templateUrl: './statistics.component.html',
  styleUrl: './statistics.component.css',
  imports: [
    FormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    BaseChartDirective,
  ],
})
export class StatisticsComponent implements OnInit {
  private http = inject(HttpClient);

  revenue = signal<RevenueResponse | null>(null);
  activity = signal<ActivityResponse | null>(null);
  fleet = signal<FleetResponse | null>(null);
  commissions = signal<CommissionReportResponse | null>(null);
  profitability = signal<ProfitabilityResponse | null>(null);
  loading = signal(false);

  /** Période par défaut : le mois en cours. */
  from = firstDayOfMonth();
  to = '';

  /** Filtre optionnel sur un chauffeur (index des ventes). */
  driverId: number | null = null;

  driverOptions: { id: number; label: string }[] = [];

  statusLabels = RIDE_STATUS_LABELS;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    let params = new HttpParams();
    if (this.from) {
      params = params.set('from', this.from + ':00');
    }
    if (this.to) {
      params = params.set('to', this.to + ':00');
    }
    const revenueParams = this.driverId !== null
      ? params.set('driverId', String(this.driverId))
      : params;

    this.http
      .get<RevenueResponse>('/api/v1/statistics/revenue', { params: revenueParams })
      .subscribe({
        next: (res) => {
          this.revenue.set(res);
          // Options du filtre chauffeur : issue de la ventilation
          this.driverOptions = res.byDriver
            .filter((d) => d.id !== null)
            .map((d) => ({ id: d.id as number, label: d.label }));
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
    this.http
      .get<ActivityResponse>('/api/v1/statistics/activity', { params })
      .subscribe((res) => this.activity.set(res));
    this.http
      .get<FleetResponse>('/api/v1/statistics/fleet', { params })
      .subscribe((res) => this.fleet.set(res));
    this.http
      .get<CommissionReportResponse>('/api/v1/statistics/commissions', { params })
      .subscribe((res) => this.commissions.set(res));
    this.http
      .get<ProfitabilityResponse>('/api/v1/statistics/profitability', { params })
      .subscribe((res) => this.profitability.set(res));
  }

  // === Indicateurs =========================================================

  totalRevenueLabel = computed(() => formatMga(this.revenue()?.totalRevenue));
  totalCommissionLabel = computed(() => formatMga(this.revenue()?.totalCommission));
  driverIncomeLabel = computed(() => formatMga(this.revenue()?.totalDriverIncome));
  averageLabel = computed(() => formatMga(this.revenue()?.averagePerRide));

  cancellationLabel = computed(() => {
    const rate = this.activity()?.cancellationRate;
    return rate === undefined ? '—' : `${rate.toFixed(1)} %`;
  });

  utilizationLabel = computed(() => {
    const rate = this.fleet()?.utilizationRate;
    return rate === undefined ? '—' : `${rate.toFixed(1)} %`;
  });

  // === Graphiques ==========================================================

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

  statusChart = computed(() => {
    const rows = this.activity()?.ridesByStatus ?? [];
    return {
      labels: rows.map((r) => RIDE_STATUS_LABELS[r.status] ?? r.status),
      datasets: [
        {
          data: rows.map((r) => r.count),
          backgroundColor: ['#ff9800', '#2196f3', '#00bcd4', '#4caf50', '#f44336'],
        },
      ],
    };
  });

  topDriversChart = computed(() => {
    const drivers = [...(this.revenue()?.byDriver ?? [])]
      .sort((a, b) => b.revenue - a.revenue)
      .slice(0, 5);
    return {
      labels: drivers.map((d) => d.label),
      datasets: [
        { label: 'CA (MGA)', data: drivers.map((d) => d.revenue), backgroundColor: '#4caf50' },
      ],
    };
  });

  topDriversOptions = {
    indexAxis: 'y' as const,
    responsive: true,
    maintainAspectRatio: false,
    scales: { x: { beginAtZero: true } },
  };

  byDriver = computed(() => this.revenue()?.byDriver ?? []);
  ridesByDriver = computed(() => this.activity()?.ridesByDriver ?? []);

  formatMga = formatMga;
}

/** Première minute du mois en cours (champ datetime-local). */
function firstDayOfMonth(): string {
  const now = new Date();
  const d = new Date(now.getFullYear(), now.getMonth(), 1);
  return toLocalInput(d);
}

/** Date → valeur de champ datetime-local (aaaa-mm-jjThh:mm). */
function toLocalInput(date: Date): string {
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}
