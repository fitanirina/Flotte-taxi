import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import {
  MaintenanceResponse,
  PageResponse,
  VehicleResponse,
} from '../../core/models';
import { MAINTENANCE_TYPE_LABELS } from '../../core/labels';

/**
 * Dialogue de maintenance : mode « plan » (planification) ou
 * « complete » (achèvement : date + coût réels).
 */
@Component({
  selector: 'app-maintenance-dialog',
  standalone: true,
  imports: [
    FormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
    MatProgressBarModule,
  ],
  template: `
    <h2 mat-dialog-title>{{ title }}</h2>
    <mat-dialog-content>
      @if (message) {
        <p class="dialog-message error">{{ message }}</p>
      }

      @if (mode === 'plan') {
        <mat-form-field appearance="outline">
          <mat-label>Véhicule</mat-label>
          <mat-select name="vehicleId" [(ngModel)]="vehicleId" required>
            @for (v of vehicles(); track v.id) {
              <mat-option [value]="v.id">{{ v.plateNumber }} — {{ v.brand }} {{ v.model }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Type d'intervention</mat-label>
          <mat-select name="taskType" [(ngModel)]="taskType" required>
            @for (t of typeOptions; track t) {
              <mat-option [value]="t">{{ typeLabels[t] }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Date prévue</mat-label>
          <input matInput type="date" name="plannedDate" [(ngModel)]="plannedDate" required />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Description</mat-label>
          <input matInput name="description" [(ngModel)]="description" maxlength="300" />
        </mat-form-field>
      } @else {
        <p class="hint-line">Intervention : <strong>{{ data?.taskLabel }}</strong></p>
        <mat-form-field appearance="outline">
          <mat-label>Date d'achèvement</mat-label>
          <input matInput type="date" name="doneDate" [(ngModel)]="doneDate" required />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Coût réel (MGA, facultatif)</mat-label>
          <input matInput type="number" min="0" step="100" name="cost" [(ngModel)]="cost" />
        </mat-form-field>
      }

      @if (saving) {
        <mat-progress-bar mode="indeterminate" />
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close type="button">Annuler</button>
      <button mat-flat-button color="primary" type="button" [disabled]="!valid || saving" (click)="save()">
        <mat-icon>check</mat-icon>
        Enregistrer
      </button>
    </mat-dialog-actions>
  `,
  styles: [
    `
      .hint-line {
        margin: 0 0 12px;
        font-size: 13.5px;
        color: #454c55;
      }
      .dialog-message {
        margin: 0 0 12px;
        padding: 8px 12px;
        background: #f9ddda;
        border-left: 3px solid #c0392b;
        color: #c0392b;
        font-size: 13px;
      }
      mat-form-field {
        width: 100%;
      }
    `,
  ],
})
export class MaintenanceDialogComponent implements OnInit {
  private http = inject(HttpClient);
  private dialogRef = inject(
    MatDialogRef<MaintenanceDialogComponent>,
  );
  data = inject<{ mode: 'plan' | 'complete'; taskId?: number; taskLabel?: string } | null>(
    MAT_DIALOG_DATA,
  );

  mode: 'plan' | 'complete' = 'plan';
  vehicles = signal<VehicleResponse[]>([]);
  vehicleId: number | null = null;
  taskType = 'VIDANGE';
  plannedDate = new Date().toISOString().slice(0, 10);
  description = '';
  doneDate = new Date().toISOString().slice(0, 10);
  cost: number | null = null;
  saving = false;
  message = '';

  typeOptions = Object.keys(MAINTENANCE_TYPE_LABELS);
  typeLabels = MAINTENANCE_TYPE_LABELS;

  get title(): string {
    return this.mode === 'plan' ? 'Planifier une intervention' : 'Terminer l’intervention';
  }

  get valid(): boolean {
    if (this.mode === 'plan') {
      return this.vehicleId !== null && this.plannedDate !== '';
    }
    return this.doneDate !== '';
  }

  ngOnInit(): void {
    this.mode = this.data?.mode ?? 'plan';
    if (this.mode === 'plan') {
      this.http
        .get<PageResponse<VehicleResponse>>('/api/v1/vehicles', {
          params: { size: '200', sort: 'plateNumber,asc' },
        })
        .subscribe((page) => this.vehicles.set(page.content));
    }
  }

  save(): void {
    if (!this.valid || this.saving) {
      return;
    }
    this.saving = true;
    this.message = '';
    const request$ =
      this.mode === 'plan'
        ? this.http.post('/api/v1/maintenance', {
            vehicleId: this.vehicleId,
            taskType: this.taskType,
            description: this.description.trim() || null,
            plannedDate: this.plannedDate,
          })
        : this.http.patch(`/api/v1/maintenance/${this.data?.taskId}/complete`, {
            doneDate: this.doneDate,
            cost: this.cost,
          });
    request$.subscribe({
      next: () => {
        this.saving = false;
        this.dialogRef.close(true);
      },
      error: (err) => {
        this.saving = false;
        this.message = err?.error?.message ?? "Erreur lors de l'enregistrement.";
      },
    });
  }
}
