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
import { PageResponse, RideResponse } from '../../core/models';
import {
  MOBILE_MONEY_LABELS,
  PAYMENT_METHOD_LABELS,
} from '../../core/labels';

/**
 * Dialogue « Enregistrer un paiement » (lot 10).
 * ENREGISTREMENT MANUEL UNIQUEMENT : aucune transaction externe.
 * Utilisable depuis la page Paiements (course à choisir) ou la fiche
 * course (course pré-remplie via MAT_DIALOG_DATA).
 */
@Component({
  selector: 'app-payment-dialog',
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
    <h2 mat-dialog-title>Enregistrer un paiement</h2>
    <mat-dialog-content>
      @if (message) {
        <p class="dialog-message error">{{ message }}</p>
      }
      <p class="hint-line">
        Saisie manuelle d'un paiement reçu — aucune transaction n'est
        effectuée automatiquement.
      </p>

      @if (fixedRideId) {
        <p class="ride-fixed">Course : <strong>{{ data?.rideLabel }}</strong></p>
      } @else {
        <mat-form-field appearance="outline">
          <mat-label>Course</mat-label>
          <mat-select name="rideId" [(ngModel)]="rideId" required>
            @for (r of rides(); track r.id) {
              <mat-option [value]="r.id">
                {{ r.reference }} — {{ r.departureAddress }} → {{ r.destinationAddress }}
              </mat-option>
            }
          </mat-select>
        </mat-form-field>
      }

      <mat-form-field appearance="outline">
        <mat-label>Montant reçu (MGA)</mat-label>
        <input matInput type="number" min="0.01" step="100" name="amount" [(ngModel)]="amount" required />
      </mat-form-field>

      <mat-form-field appearance="outline">
        <mat-label>Mode de paiement</mat-label>
        <mat-select name="method" [(ngModel)]="method" required>
          @for (m of methodOptions; track m) {
            <mat-option [value]="m">{{ methodLabels[m] }}</mat-option>
          }
        </mat-select>
      </mat-form-field>

      @if (method === 'MOBILE_MONEY') {
        <mat-form-field appearance="outline">
          <mat-label>Opérateur Mobile Money</mat-label>
          <mat-select name="operator" [(ngModel)]="operator" required>
            @for (o of operatorOptions; track o) {
              <mat-option [value]="o">{{ operatorLabels[o] }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
      }

      <mat-form-field appearance="outline">
        <mat-label>Référence de la transaction (facultatif)</mat-label>
        <input matInput name="reference" [(ngModel)]="reference" maxlength="100" placeholder="Ex. : MV-2611-88421" />
      </mat-form-field>

      <mat-form-field appearance="outline">
        <mat-label>Reçu le (facultatif : maintenant)</mat-label>
        <input matInput type="datetime-local" name="receivedAt" [(ngModel)]="receivedAt" />
      </mat-form-field>

      <mat-form-field appearance="outline">
        <mat-label>Remarques</mat-label>
        <textarea matInput name="notes" [(ngModel)]="notes" maxlength="300" rows="2"></textarea>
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
      .hint-line {
        margin: 0 0 12px;
        font-size: 12.5px;
        color: #6f7782;
      }
      .ride-fixed {
        margin: 0 0 12px;
        padding: 8px 12px;
        background: #eef3f8;
        border-left: 3px solid #17324d;
        font-size: 13.5px;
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
export class PaymentDialogComponent implements OnInit {
  private http = inject(HttpClient);
  private dialogRef = inject(MatDialogRef<PaymentDialogComponent>);
  data = inject<{ rideId?: number; rideLabel?: string }>(MAT_DIALOG_DATA);

  rides = signal<RideResponse[]>([]);

  rideId: number | null = null;
  amount: number | null = null;
  method = 'ESPECES';
  operator = '';
  reference = '';
  receivedAt = '';
  notes = '';
  saving = false;
  message = '';

  methodOptions = Object.keys(PAYMENT_METHOD_LABELS);
  operatorOptions = Object.keys(MOBILE_MONEY_LABELS);
  methodLabels = PAYMENT_METHOD_LABELS;
  operatorLabels = MOBILE_MONEY_LABELS;

  get fixedRideId(): number | null {
    return this.data?.rideId ?? null;
  }

  get valid(): boolean {
    const rideOk = this.fixedRideId !== null || this.rideId !== null;
    const operatorOk = this.method !== 'MOBILE_MONEY' || this.operator !== '';
    return rideOk && this.amount !== null && this.amount > 0 && operatorOk;
  }

  ngOnInit(): void {
    if (!this.fixedRideId) {
      this.http
        .get<PageResponse<RideResponse>>('/api/v1/rides', {
          params: { size: '200', sort: 'scheduledAt,desc' },
        })
        .subscribe((page) => this.rides.set(page.content));
    }
  }

  save(): void {
    if (!this.valid || this.saving) {
      return;
    }
    this.saving = true;
    this.message = '';
    this.http
      .post('/api/v1/payments', {
        rideId: this.fixedRideId ?? this.rideId,
        amount: this.amount,
        method: this.method,
        operator: this.method === 'MOBILE_MONEY' ? this.operator : null,
        reference: this.reference.trim() || null,
        receivedAt: this.receivedAt || null,
        notes: this.notes.trim() || null,
      })
      .subscribe({
        next: () => {
          this.saving = false;
          this.dialogRef.close(true);
        },
        error: (err) => {
          this.saving = false;
          this.message = err?.error?.message ?? "Erreur lors de l'enregistrement du paiement.";
        },
      });
  }
}
