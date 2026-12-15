import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Router, RouterLink } from '@angular/router';
import { ClientResponse, EstimateResponse, RideResponse } from '../../core/models';
import { RIDE_TYPE_LABELS } from '../../core/labels';

/** Création d'une course : POST /api/v1/rides (statut EN_ATTENTE). */
@Component({
  selector: 'app-ride-form',
  templateUrl: './ride-form.component.html',
  styleUrl: './ride-form.component.css',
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
export class RideFormComponent implements OnInit {
  private http = inject(HttpClient);
  private router = inject(Router);

  clients = signal<ClientResponse[]>([]);
  saving = signal(false);

  // Formulaire
  clientId: number | null = null;
  departureAddress = '';
  destinationAddress = '';
  scheduledAt = '';
  passengers = 1;
  estimatedDistanceKm: number | null = null;
  estimatedFare: number | null = null;
  rideType = 'COURSE_IMMEDIATE';
  rideTypeOptions = Object.keys(RIDE_TYPE_LABELS);
  rideTypeLabels = RIDE_TYPE_LABELS;

  ngOnInit(): void {
    this.http
      .get<{ content: ClientResponse[] }>('/api/v1/clients', {
        params: { status: 'ACTIF', size: '200', sort: 'lastName,asc' },
      })
      .subscribe((page) => this.clients.set(page.content));
  }

  get valid(): boolean {
    return (
      this.clientId !== null &&
      this.departureAddress.trim() !== '' &&
      this.destinationAddress.trim() !== '' &&
      this.scheduledAt !== '' &&
      this.passengers >= 1
    );
  }

  /** Calcule le tarif avec la grille tarifaire du serveur (bouton réel). */
  calcFare(): void {
    if (this.estimatedDistanceKm === null) {
      return;
    }
    this.http
      .get<EstimateResponse>('/api/v1/pricing/estimate', {
        params: { distanceKm: this.estimatedDistanceKm, rideType: this.rideType },
      })
      .subscribe({
        next: (res) => (this.estimatedFare = Number(res.estimatedFare)),
        error: () => undefined,
      });
  }

  save(): void {
    if (!this.valid || this.saving()) {
      return;
    }
    this.saving.set(true);
    const body: Record<string, unknown> = {
      clientId: this.clientId,
      departureAddress: this.departureAddress.trim(),
      destinationAddress: this.destinationAddress.trim(),
      scheduledAt: this.scheduledAt,
      passengers: this.passengers,
    };
    if (this.estimatedDistanceKm !== null) {
      body['estimatedDistanceKm'] = this.estimatedDistanceKm;
    }
    if (this.estimatedFare !== null) {
      body['estimatedFare'] = this.estimatedFare;
    }
    body['rideType'] = this.rideType || 'COURSE_IMMEDIATE';
    this.http.post<RideResponse>('/api/v1/rides', body).subscribe({
      next: (ride) => {
        this.saving.set(false);
        this.router.navigate(['/rides', ride.id]);
      },
      error: () => this.saving.set(false),
    });
  }
}
