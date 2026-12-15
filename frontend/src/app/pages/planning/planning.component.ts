import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { PageResponse, PlanningConflictResponse, RideResponse } from '../../core/models';
import { formatDateTime } from '../../core/labels';

/** Jour du calendrier (null = case vide de complément). */
type Cell = { date: string; day: number; rides: RideResponse[] } | null;

/**
 * Page Planning (lot 12) : calendrier mensuel des courses réelles +
 * panneau des conflits de créneaux (chauffeur / véhicule), calculés
 * côté serveur avec la même règle que l'attribution.
 */
@Component({
  selector: 'app-planning',
  templateUrl: './planning.component.html',
  styleUrl: './planning.component.css',
  imports: [MatButtonModule, MatIconModule],
})
export class PlanningComponent implements OnInit {
  private http = inject(HttpClient);
  private router = inject(Router);

  rides = signal<RideResponse[]>([]);
  conflicts = signal<PlanningConflictResponse[]>([]);
  loading = signal(false);

  year = new Date().getFullYear();
  month = new Date().getMonth(); // 0-based
  monthLabel = '';
  cells: Cell[] = [];

  formatDateTime = formatDateTime;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    const first = new Date(this.year, this.month, 1);
    const last = new Date(this.year, this.month + 1, 0);
    const from = `${this.iso(first)}T00:00:00`;
    const to = `${this.iso(last)}T23:59:59`;
    const params = new HttpParams()
      .set('from', from)
      .set('to', to)
      .set('size', '200')
      .set('sort', 'scheduledAt,asc');

    this.monthLabel = first.toLocaleDateString('fr-FR', {
      month: 'long',
      year: 'numeric',
    });

    this.http
      .get<PageResponse<RideResponse>>('/api/v1/rides', { params })
      .subscribe({
        next: (page) => {
          this.rides.set(page.content);
          this.buildCells(page.content);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });

    const conflictParams = new HttpParams().set('from', from).set('to', to);
    this.http
      .get<PlanningConflictResponse[]>('/api/v1/planning/conflicts', { params: conflictParams })
      .subscribe({
        next: (list) => this.conflicts.set(list),
        error: () => this.conflicts.set([]),
      });
  }

  prevMonth(): void {
    this.month--;
    if (this.month < 0) {
      this.month = 11;
      this.year--;
    }
    this.load();
  }

  nextMonth(): void {
    this.month++;
    if (this.month > 11) {
      this.month = 0;
      this.year++;
    }
    this.load();
  }

  goToday(): void {
    const now = new Date();
    this.year = now.getFullYear();
    this.month = now.getMonth();
    this.load();
  }

  openRide(ride: RideResponse): void {
    this.router.navigate(['/rides', ride.id]);
  }

  openRideId(id: number): void {
    this.router.navigate(['/rides', id]);
  }

  isToday(date: string): boolean {
    return date === this.iso(new Date());
  }

  statusClass(ride: RideResponse): string {
    return 'ride-chip chip-' + ride.status;
  }

  rideTitle(ride: RideResponse): string {
    const driver = ride.driver
      ? `${ride.driver.firstName} ${ride.driver.lastName}`
      : 'Non assignée';
    return `${ride.departureAddress} → ${ride.destinationAddress} · ${driver}`;
  }

  // --- Conflits -----------------------------------------------------------

  whoLabel(c: PlanningConflictResponse): string {
    if (c.conflictType === 'DRIVER') {
      return `Chauffeur ${c.rideA.driverLabel ?? ''}`;
    }
    if (c.conflictType === 'VEHICLE') {
      return `Véhicule ${c.rideA.vehiclePlate ?? ''}`;
    }
    return `Chauffeur ${c.rideA.driverLabel ?? ''} + véhicule ${c.rideA.vehiclePlate ?? ''}`;
  }

  overlapMinutes(c: PlanningConflictResponse): number {
    const start = new Date(c.overlapStart).getTime();
    const end = new Date(c.overlapEnd).getTime();
    return Math.max(1, Math.round((end - start) / 60000));
  }

  // --- Construction du calendrier ------------------------------------------

  private buildCells(rides: RideResponse[]): void {
    const first = new Date(this.year, this.month, 1);
    const daysInMonth = new Date(this.year, this.month + 1, 0).getDate();
    const offset = (first.getDay() + 6) % 7; // lundi = 0

    const byDate = new Map<string, RideResponse[]>();
    for (const ride of rides) {
      const key = ride.scheduledAt.slice(0, 10);
      const list = byDate.get(key) ?? [];
      list.push(ride);
      byDate.set(key, list);
    }

    const cells: Cell[] = [];
    for (let i = 0; i < offset; i++) {
      cells.push(null);
    }
    for (let day = 1; day <= daysInMonth; day++) {
      const date = `${this.year}-${String(this.month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
      cells.push({ date, day, rides: byDate.get(date) ?? [] });
    }
    while (cells.length % 7 !== 0) {
      cells.push(null);
    }
    this.cells = cells;
  }

  private iso(date: Date): string {
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const d = String(date.getDate()).padStart(2, '0');
    return `${date.getFullYear()}-${m}-${d}`;
  }
}
