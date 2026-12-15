import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatDialog } from '@angular/material/dialog';
import { AuthService } from '../../core/auth.service';
import { PaymentDialogComponent } from '../payments/payment-dialog.component';
import {
  MOBILE_MONEY_LABELS,
  PAYMENT_METHOD_LABELS,
  RIDE_STATUS_LABELS,
  RIDE_TYPE_LABELS,
  formatDateTime,
  formatMga,
} from '../../core/labels';
import {
  CandidateResponse,
  RideDetailResponse,
  RideResponse,
  RideStatusHistoryItem,
  PageResponse,
  PaymentResponse,
} from '../../core/models';

/**
 * Fiche d'une course : informations, historique des statuts et actions
 * du cycle de vie (attribution avec candidats classés par score,
 * démarrage, achèvement calculé côté serveur, annulation motivée).
 */
@Component({
  selector: 'app-ride-detail',
  templateUrl: './ride-detail.component.html',
  styleUrl: './ride-detail.component.css',
  imports: [
    FormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
  ],
})
export class RideDetailComponent implements OnInit {
  private http = inject(HttpClient);
  private route = inject(ActivatedRoute);
  private auth = inject(AuthService);
  private dialog = inject(MatDialog);

  rideId = 0;
  detail = signal<RideDetailResponse | null>(null);
  candidates = signal<CandidateResponse[]>([]);
  showCandidates = signal(false);

  // Attribution
  pendingDriverId: number | null = null;
  pendingVehicleId: number | null = null;
  pendingOverride = signal(false);
  overrideReason = '';

  // Achèvement
  showComplete = signal(false);
  completeFare: number | null = null;
  completeMethod = 'ESPECES';
  completeOperator = '';
  paymentMethods = Object.keys(PAYMENT_METHOD_LABELS);
  operators = Object.keys(MOBILE_MONEY_LABELS);
  rideTypeLabels = RIDE_TYPE_LABELS;
  paymentLabels = PAYMENT_METHOD_LABELS;
  operatorLabels = MOBILE_MONEY_LABELS;
  completeSupplement: number | null = null;
  completeDiscount: number | null = null;
  completeDistance: number | null = null;

  // Annulation
  showCancel = signal(false);
  cancelReason = '';

  saving = signal(false);
  payments = signal<PaymentResponse[]>([]);

  /** Droit d'agir sur le cycle de vie (DISPATCHER / MANAGER / ADMIN). */
  canDispatch = this.auth.hasAnyRole(['DISPATCHER', 'MANAGER', 'ADMIN']);

  ngOnInit(): void {
    this.rideId = Number(this.route.snapshot.paramMap.get('id'));
    this.load();
    if (this.canDispatch) {
      this.loadPayments();
    }
  }

  load(): void {
    this.http
      .get<RideDetailResponse>(`/api/v1/rides/${this.rideId}`)
      .subscribe((detail) => this.detail.set(detail));
  }

  /** Paiements enregistrés pour cette course (rôles opérationnels). */
  loadPayments(): void {
    this.http
      .get<PageResponse<PaymentResponse>>('/api/v1/payments', {
        params: { rideId: this.rideId, size: '50', sort: 'receivedAt,desc' },
      })
      .subscribe((page) => this.payments.set(page.content));
  }

  /** Ouvre le dialogue d'enregistrement (course pré-remplie). */
  openPaymentDialog(): void {
    this.dialog
      .open(PaymentDialogComponent, {
        data: { rideId: this.rideId, rideLabel: this.ride?.reference },
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.loadPayments();
        }
      });
  }

  /** Total enregistré (somme des paiements). */
  totalPaid(): number {
    return this.payments().reduce((sum, p) => sum + Number(p.amount), 0);
  }

  get ride(): RideResponse | null {
    return this.detail()?.ride ?? null;
  }

  get history(): RideStatusHistoryItem[] {
    return this.detail()?.history ?? [];
  }

  // === Attribution =========================================================

  /** Affiche les candidats éligibles (chargés à la demande). */
  toggleCandidates(): void {
    this.showCandidates.set(!this.showCandidates());
    if (this.showCandidates() && this.candidates().length === 0) {
      this.http
        .get<CandidateResponse[]>(`/api/v1/rides/${this.rideId}/candidates`)
        .subscribe((list) => this.candidates.set(list));
    }
  }

  /**
   * Choix d'un candidat :
   * - rang 1 → attribution directe ;
   * - autre rang → saisie obligatoire d'un motif de dérogation.
   */
  selectCandidate(candidate: CandidateResponse): void {
    this.pendingDriverId = candidate.driver.id;
    this.pendingVehicleId = candidate.vehicle?.id ?? null;
    this.overrideReason = '';
    if (candidate.rank === 1) {
      this.assign();
    } else {
      this.pendingOverride.set(true);
    }
  }

  confirmOverride(): void {
    if (!this.overrideReason.trim()) {
      return;
    }
    this.pendingOverride.set(false);
    this.assign();
  }

  cancelOverride(): void {
    this.pendingOverride.set(false);
    this.pendingDriverId = null;
    this.overrideReason = '';
  }

  private assign(): void {
    if (this.pendingDriverId === null || this.saving()) {
      return;
    }
    const body: Record<string, unknown> = { driverId: this.pendingDriverId };
    if (this.pendingVehicleId !== null) {
      body['vehicleId'] = this.pendingVehicleId;
    }
    if (this.overrideReason.trim()) {
      body['overrideReason'] = this.overrideReason.trim();
    }
    this.saving.set(true);
    this.http
      .post<RideResponse>(`/api/v1/rides/${this.rideId}/assign`, body)
      .subscribe({
        next: () => this.afterAction(),
        error: () => this.saving.set(false),
      });
  }

  // === Démarrage / achèvement / annulation =================================

  start(): void {
    this.saving.set(true);
    this.http
      .post<RideResponse>(`/api/v1/rides/${this.rideId}/start`, {})
      .subscribe({
        next: () => this.afterAction(),
        error: () => this.saving.set(false),
      });
  }

  complete(): void {
    if (this.completeFare === null || this.saving()) {
      return;
    }
    const body: Record<string, unknown> = { finalFare: this.completeFare };
    body['paymentMethod'] = this.completeMethod || null;
    body['paymentOperator'] =
      this.completeMethod === 'MOBILE_MONEY' && this.completeOperator
        ? this.completeOperator
        : null;
    if (this.completeSupplement !== null) {
      body['supplement'] = this.completeSupplement;
    }
    if (this.completeDiscount !== null) {
      body['discount'] = this.completeDiscount;
    }
    if (this.completeDistance !== null) {
      body['actualDistanceKm'] = this.completeDistance;
    }
    this.saving.set(true);
    this.http
      .post<RideResponse>(`/api/v1/rides/${this.rideId}/complete`, body)
      .subscribe({
        next: () => this.afterAction(),
        error: () => this.saving.set(false),
      });
  }

  cancel(): void {
    if (!this.cancelReason.trim() || this.saving()) {
      return;
    }
    this.saving.set(true);
    this.http
      .post<RideResponse>(`/api/v1/rides/${this.rideId}/cancel`, {
        reason: this.cancelReason.trim(),
      })
      .subscribe({
        next: () => this.afterAction(),
        error: () => this.saving.set(false),
      });
  }

  private afterAction(): void {
    this.saving.set(false);
    this.showCandidates.set(false);
    this.showCancel.set(false);
    this.showComplete.set(false);
    this.candidates.set([]);
    this.pendingDriverId = null;
    this.pendingOverride.set(false);
    this.overrideReason = '';
    this.cancelReason = '';
    this.load();
  }

  // === Libellés ============================================================

  statusLabel(): string {
    return this.ride ? (RIDE_STATUS_LABELS[this.ride.status] ?? this.ride.status) : '';
  }

  /** Libellé français de n'importe quel statut (historique). */
  statusText(status: string): string {
    return RIDE_STATUS_LABELS[status] ?? status;
  }

  statusClass(): string {
    return `chip chip-${this.ride?.status ?? ''}`;
  }

  formatDateTime = formatDateTime;
  formatMga = formatMga;
}
