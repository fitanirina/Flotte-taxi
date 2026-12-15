import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import {
  MaintenanceResponse,
  PageResponse,
  VehicleResponse,
} from '../../core/models';
import {
  MAINTENANCE_STATUS_LABELS,
  MAINTENANCE_TYPE_LABELS,
  formatDate,
  formatMga,
} from '../../core/labels';
import { MaintenanceDialogComponent } from './maintenance-dialog.component';

/** Page Maintenance (lot 11) : plan d'interventions réel. */
@Component({
  selector: 'app-maintenance',
  templateUrl: './maintenance.component.html',
  styleUrl: './maintenance.component.css',
  imports: [
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatDialogModule,
  ],
})
export class MaintenanceComponent implements OnInit {
  private http = inject(HttpClient);
  private dialog = inject(MatDialog);

  tasks = signal<MaintenanceResponse[]>([]);
  vehicles = signal<VehicleResponse[]>([]);
  loading = signal(false);

  vehicleId: number | null = null;
  status = '';
  statusLabels = MAINTENANCE_STATUS_LABELS;
  statusOptions = Object.keys(MAINTENANCE_STATUS_LABELS);
  typeLabels = MAINTENANCE_TYPE_LABELS;

  formatMga = formatMga;
  formatDate = formatDate;

  ngOnInit(): void {
    this.http
      .get<PageResponse<VehicleResponse>>('/api/v1/vehicles', {
        params: { size: '200', sort: 'plateNumber,asc' },
      })
      .subscribe((page) => this.vehicles.set(page.content));
    this.load();
  }

  load(): void {
    this.loading.set(true);
    let params = new HttpParams();
    if (this.vehicleId !== null) {
      params = params.set('vehicleId', String(this.vehicleId));
    }
    if (this.status) {
      params = params.set('status', this.status);
    }
    this.http
      .get<MaintenanceResponse[]>('/api/v1/maintenance', { params })
      .subscribe({
        next: (list) => {
          this.tasks.set(list);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
  }

  openPlanDialog(): void {
    this.dialog
      .open(MaintenanceDialogComponent, { data: { mode: 'plan' } })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.load();
        }
      });
  }

  openCompleteDialog(task: MaintenanceResponse): void {
    this.dialog
      .open(MaintenanceDialogComponent, {
        data: {
          mode: 'complete',
          taskId: task.id,
          taskLabel: `${task.vehicle.plateNumber} — ${this.typeLabels[task.taskType] ?? task.taskType}`,
        },
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.load();
        }
      });
  }

  start(task: MaintenanceResponse): void {
    this.http.patch(`/api/v1/maintenance/${task.id}/start`, {}).subscribe({
      next: () => this.load(),
      error: () => undefined,
    });
  }

  remove(task: MaintenanceResponse): void {
    this.http.delete(`/api/v1/maintenance/${task.id}`).subscribe({
      next: () => this.load(),
      error: () => undefined,
    });
  }

  isOverdue(task: MaintenanceResponse): boolean {
    return (
      task.status === 'PLANIFIEE' &&
      !!task.plannedDate &&
      task.plannedDate < new Date().toISOString().slice(0, 10)
    );
  }

  statusClass(task: MaintenanceResponse): string {
    if (this.isOverdue(task)) {
      return 'chip chip-LATE';
    }
    return 'chip chip-' + task.status;
  }

  statusLabel(task: MaintenanceResponse): string {
    if (this.isOverdue(task)) {
      return 'En retard';
    }
    return this.statusLabels[task.status] ?? task.status;
  }

  vehicleLabel(task: MaintenanceResponse): string {
    return `${task.vehicle.plateNumber} — ${task.vehicle.brand} ${task.vehicle.model}`;
  }
}
