import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { AvailabilityResponse } from '../../core/models';
import { formatDateTime } from '../../core/labels';

/** Écran « Disponibilité » : chauffeurs et véhicules non archivés, actualisable. */
@Component({
  selector: 'app-availability',
  templateUrl: './availability.component.html',
  styleUrl: './availability.component.css',
  imports: [MatCardModule, MatButtonModule, MatIconModule],
})
export class AvailabilityComponent implements OnInit {
  private http = inject(HttpClient);

  data = signal<AvailabilityResponse | null>(null);

  driverStatusLabels: Record<string, string> = {
    DISPONIBLE: 'Disponible',
    EN_COURSE: 'En course',
    EN_PAUSE: 'En pause',
    INDISPONIBLE: 'Indisponible',
    SUSPENDU: 'Suspendu',
  };

  vehicleStatusLabels: Record<string, string> = {
    DISPONIBLE: 'Disponible',
    EN_COURSE: 'En course',
    MAINTENANCE: 'En maintenance',
    HORS_SERVICE: 'Hors service',
  };

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.http.get<AvailabilityResponse>('/api/v1/fleet/availability').subscribe({
      next: (res) => this.data.set(res),
    });
  }

  get availableDrivers() {
    return this.data()?.drivers.filter((d) => d.status === 'DISPONIBLE') ?? [];
  }

  get busyDrivers() {
    return this.data()?.drivers.filter((d) => d.status === 'EN_COURSE') ?? [];
  }

  get availableVehicles() {
    return this.data()?.vehicles.filter((v) => v.status === 'DISPONIBLE') ?? [];
  }

  get busyVehicles() {
    return this.data()?.vehicles.filter((v) => v.status === 'EN_COURSE') ?? [];
  }

  formatDateTime = formatDateTime;
}
