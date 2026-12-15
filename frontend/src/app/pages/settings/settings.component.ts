import { HttpClient } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { FinanceSetting, PricingResponse, ScoringSetting } from '../../core/models';

/**
 * Écran « Paramètres » (ADMIN) : poids de l'algorithme d'attribution
 * (somme obligatoirement égale à 1) et paramètres financiers.
 */
@Component({
  selector: 'app-settings',
  templateUrl: './settings.component.html',
  styleUrl: './settings.component.css',
  imports: [
    FormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
  ],
})
export class SettingsComponent implements OnInit {
  private http = inject(HttpClient);

  weights = signal<{ code: string; label: string; weight: number }[]>([]);
  finance = signal<FinanceSetting | null>(null);

  // Formulaire financier
  commissionType: 'PERCENTAGE' | 'FIXED' = 'PERCENTAGE';
  commissionValue: number | null = null;
  currency = 'MGA';
  timezone = 'Africa/Antananarivo';

  savingScoring = signal(false);
  savingFinance = signal(false);
  pricing = signal<PricingResponse | null>(null);
  savingPricing = signal(false);
  baseFare: number | null = null;
  pricePerKm: number | null = null;
  minimumFare: number | null = null;
  airportSurcharge: number | null = null;

  /** Exposé pour les calculs de largeur de barre dans le gabarit. */
  Math = Math;

  /**
   * Recrée le tableau des poids pour que la somme réactive
   * (computed) se recalcule après chaque saisie.
   */
  touch(): void {
    this.weights.set([...this.weights()]);
  }

  /** Somme des poids (doit être égale à 1). */
  weightSum = computed(() =>
    this.weights().reduce((sum, w) => sum + Number(w.weight || 0), 0),
  );

  /** Tolérance identique au backend (± 0,0001). */
  sumValid = computed(() => Math.abs(this.weightSum() - 1) <= 0.0001);

  ngOnInit(): void {
    this.http.get<ScoringSetting[]>('/api/v1/settings/scoring').subscribe((rows) => {
      this.weights.set(rows.map((r) => ({ ...r, weight: Number(r.weight) })));
    });
    this.http.get<FinanceSetting>('/api/v1/settings/finance').subscribe((f) => {
      this.finance.set(f);
      this.commissionType = f.commissionType;
      this.commissionValue = Number(f.commissionValue);
      this.currency = f.currency;
      this.timezone = f.timezone;
    });
    this.http.get<PricingResponse>('/api/v1/settings/pricing').subscribe((p) => {
      this.pricing.set(p);
      this.baseFare = Number(p.baseFare);
      this.pricePerKm = Number(p.pricePerKm);
      this.minimumFare = Number(p.minimumFare);
      this.airportSurcharge = Number(p.airportSurcharge);
    });
  }

  saveScoring(): void {
    if (!this.sumValid() || this.savingScoring()) {
      return;
    }
    this.savingScoring.set(true);
    this.http
      .put<ScoringSetting[]>('/api/v1/settings/scoring', {
        weights: this.weights().map((w) => ({
          code: w.code,
          weight: Number(w.weight),
        })),
      })
      .subscribe({
        next: (rows) => {
          this.weights.set(rows.map((r) => ({ ...r, weight: Number(r.weight) })));
          this.savingScoring.set(false);
        },
        error: () => this.savingScoring.set(false),
      });
  }

  savePricing(): void {
    if (
      this.baseFare === null ||
      this.pricePerKm === null ||
      this.minimumFare === null ||
      this.airportSurcharge === null ||
      this.savingPricing()
    ) {
      return;
    }
    this.savingPricing.set(true);
    this.http
      .put<PricingResponse>('/api/v1/settings/pricing', {
        baseFare: this.baseFare,
        pricePerKm: this.pricePerKm,
        minimumFare: this.minimumFare,
        airportSurcharge: this.airportSurcharge,
      })
      .subscribe({
        next: (p) => {
          this.pricing.set(p);
          this.baseFare = Number(p.baseFare);
          this.pricePerKm = Number(p.pricePerKm);
          this.minimumFare = Number(p.minimumFare);
          this.airportSurcharge = Number(p.airportSurcharge);
          this.savingPricing.set(false);
        },
        error: () => this.savingPricing.set(false),
      });
  }

  saveFinance(): void {
    if (this.commissionValue === null || this.savingFinance()) {
      return;
    }
    this.savingFinance.set(true);
    this.http
      .put<FinanceSetting>('/api/v1/settings/finance', {
        commissionType: this.commissionType,
        commissionValue: this.commissionValue,
        currency: this.currency,
        timezone: this.timezone,
      })
      .subscribe({
        next: (f) => {
          this.finance.set(f);
          this.savingFinance.set(false);
        },
        error: () => this.savingFinance.set(false),
      });
  }
}
