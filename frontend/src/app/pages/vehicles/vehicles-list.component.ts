import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { FUEL_TYPE_LABELS } from '../../core/labels';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { PageResponse, VehicleResponse } from '../../core/models';
import { VEHICLE_STATUS_LABELS, formatDateTime, formatDate } from '../../core/labels';
import { VehicleHistoryDialog } from './vehicle-history.dialog';

/** Liste des véhicules : recherche, filtres, statuts, historique, archivage. */
@Component({
  selector: 'app-vehicles-list',
  templateUrl: './vehicles-list.component.html',
  styleUrl: './vehicles-list.component.css',
  imports: [
    FormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule,
    MatButtonModule,
    MatIconModule,
    MatPaginatorModule,
    MatDialogModule,
  ],
})
export class VehiclesListComponent implements OnInit {
  private http = inject(HttpClient);
  private router = inject(Router);
  fuelLabels = FUEL_TYPE_LABELS;
  private dialog = inject(MatDialog);

  vehicles = signal<VehicleResponse[]>([]);
  total = signal(0);
  page = signal(0);
  size = 20;

  q = '';
  status = '';
  archived = false;

  statusOptions = Object.entries(VEHICLE_STATUS_LABELS).map(([value, label]) => ({
    value,
    label,
  }));
  labels = VEHICLE_STATUS_LABELS;
  formatDate = formatDate;

  /** Échéance passée → affichage d'alerte. */
  isExpired(date: string | null): boolean {
    return !!date && date < this.today();
  }

  private today(): string {
    return new Date().toISOString().slice(0, 10);
  }

  /** Historique des courses du véhicule (filtre serveur réel). */
  history(vehicle: VehicleResponse): void {
    this.router.navigate(['/rides'], {
      queryParams: {
        vehicleId: vehicle.id,
        vehicleLabel: `${vehicle.brand} ${vehicle.model} · ${vehicle.plateNumber}`,
      },
    });
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    let params = new HttpParams()
      .set('page', this.page())
      .set('size', this.size)
      .set('sort', 'id')
      .set('archived', String(this.archived));
    if (this.q.trim()) {
      params = params.set('q', this.q.trim());
    }
    if (this.status) {
      params = params.set('status', this.status);
    }
    this.http
      .get<PageResponse<VehicleResponse>>('/api/v1/vehicles', { params })
      .subscribe((page) => {
        this.vehicles.set(page.content);
        this.total.set(page.totalElements);
      });
  }

  search(): void {
    this.page.set(0);
    this.load();
  }

  onPage(event: PageEvent): void {
    this.page.set(event.pageIndex);
    this.size = event.pageSize;
    this.load();
  }

  changeStatus(vehicle: VehicleResponse, status: string): void {
    this.http
      .patch<VehicleResponse>(`/api/v1/vehicles/${vehicle.id}/status`, { status })
      .subscribe(() => this.load());
  }

  archive(vehicle: VehicleResponse): void {
    if (!confirm(`Archiver le véhicule ${vehicle.plateNumber} ? (opération réversible)`)) {
      return;
    }
    this.http.delete(`/api/v1/vehicles/${vehicle.id}`).subscribe({
      next: () => this.load(),
      error: () => undefined,
    });
  }

  restore(vehicle: VehicleResponse): void {
    this.http
      .post<VehicleResponse>(`/api/v1/vehicles/${vehicle.id}/restore`, {})
      .subscribe(() => this.load());
  }

  /** Ouvre l'historique des statuts / kilométrages du véhicule. */
  showHistory(vehicle: VehicleResponse): void {
    this.dialog.open(VehicleHistoryDialog, {
      data: { vehicleId: vehicle.id, plateNumber: vehicle.plateNumber },
      width: '720px',
    });
  }

  formatDateTime = formatDateTime;
}
