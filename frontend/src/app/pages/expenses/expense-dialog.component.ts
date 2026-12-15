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
import { PageResponse, VehicleResponse } from '../../core/models';
import { EXPENSE_CATEGORY_LABELS } from '../../core/labels';

/** Dialogue « Nouvelle dépense » (saisie manuelle). */
@Component({
  selector: 'app-expense-dialog',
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
    <h2 mat-dialog-title>Nouvelle dépense</h2>
    <mat-dialog-content>
      @if (message) {
        <p class="dialog-message error">{{ message }}</p>
      }
      <mat-form-field appearance="outline">
        <mat-label>Véhicule (facultatif)</mat-label>
        <mat-select name="vehicleId" [(ngModel)]="vehicleId">
          <mat-option [value]="null">Dépense générale</mat-option>
          @for (v of vehicles(); track v.id) {
            <mat-option [value]="v.id">{{ v.plateNumber }} — {{ v.brand }} {{ v.model }}</mat-option>
          }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Catégorie</mat-label>
        <mat-select name="category" [(ngModel)]="category" required>
          @for (c of categoryOptions; track c) {
            <mat-option [value]="c">{{ categoryLabels[c] }}</mat-option>
          }
        </mat-select>
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Montant (MGA)</mat-label>
        <input matInput type="number" min="0.01" step="100" name="amount" [(ngModel)]="amount" required />
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Date</mat-label>
        <input matInput type="date" name="expenseDate" [(ngModel)]="expenseDate" required />
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Description</mat-label>
        <input matInput name="description" [(ngModel)]="description" maxlength="300" />
      </mat-form-field>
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
export class ExpenseDialogComponent implements OnInit {
  private http = inject(HttpClient);
  private dialogRef = inject(MatDialogRef<ExpenseDialogComponent>);
  data = inject<{ vehicleId?: number } | null>(MAT_DIALOG_DATA);

  vehicles = signal<VehicleResponse[]>([]);
  vehicleId: number | null = null;
  category = 'CARBURANT';
  amount: number | null = null;
  expenseDate = new Date().toISOString().slice(0, 10);
  description = '';
  saving = false;
  message = '';

  categoryOptions = Object.keys(EXPENSE_CATEGORY_LABELS);
  categoryLabels = EXPENSE_CATEGORY_LABELS;

  get valid(): boolean {
    return this.amount !== null && this.amount > 0 && this.expenseDate !== '';
  }

  ngOnInit(): void {
    this.vehicleId = this.data?.vehicleId ?? null;
    this.http
      .get<PageResponse<VehicleResponse>>('/api/v1/vehicles', {
        params: { size: '200', sort: 'plateNumber,asc' },
      })
      .subscribe((page) => this.vehicles.set(page.content));
  }

  save(): void {
    if (!this.valid || this.saving) {
      return;
    }
    this.saving = true;
    this.message = '';
    this.http
      .post('/api/v1/expenses', {
        vehicleId: this.vehicleId,
        category: this.category,
        amount: this.amount,
        expenseDate: this.expenseDate,
        description: this.description.trim() || null,
      })
      .subscribe({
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
