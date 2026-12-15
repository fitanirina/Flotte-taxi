import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { VehicleResponse } from '../../core/models';
import { FUEL_TYPE_LABELS } from '../../core/labels';

/** Création / édition d'un véhicule (POST ou PUT /api/v1/vehicles). */
@Component({
  selector: 'app-vehicle-form',
  templateUrl: './vehicle-form.component.html',
  styleUrl: './vehicle-form.component.css',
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
export class VehicleFormComponent implements OnInit {
  private http = inject(HttpClient);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  vehicleId: number | null = null;
  saving = signal(false);
  loaded = signal(false);

  plateNumber = '';
  brand = '';
  model = '';
  modelYear: number | null = null;
  capacity: number | null = null;
  mileage: number | null = null;
  status = 'DISPONIBLE';
  inServiceDate = '';
  maintenanceNotes = '';
  fuelType = '';
  color = '';
  insuranceExpiry = '';
  inspectionExpiry = '';
  fuelTypeOptions = Object.keys(FUEL_TYPE_LABELS);
  fuelTypeLabels = FUEL_TYPE_LABELS;

  get isEdit(): boolean {
    return this.vehicleId !== null;
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.vehicleId = idParam ? Number(idParam) : null;
    if (this.isEdit) {
      this.http.get<VehicleResponse>(`/api/v1/vehicles/${this.vehicleId}`).subscribe({
        next: (vehicle) => {
          this.plateNumber = vehicle.plateNumber;
          this.brand = vehicle.brand;
          this.model = vehicle.model;
          this.modelYear = vehicle.modelYear;
          this.capacity = vehicle.capacity;
          this.mileage = vehicle.mileage;
          this.inServiceDate = vehicle.inServiceDate ?? '';
          this.maintenanceNotes = vehicle.maintenanceNotes ?? '';
          this.fuelType = vehicle.fuelType ?? '';
          this.color = vehicle.color ?? '';
          this.insuranceExpiry = vehicle.insuranceExpiry ?? '';
          this.inspectionExpiry = vehicle.inspectionExpiry ?? '';
          this.loaded.set(true);
        },
        error: () => this.router.navigate(['/vehicles']),
      });
    } else {
      this.loaded.set(true);
    }
  }

  get valid(): boolean {
    return (
      this.plateNumber.trim() !== '' &&
      this.brand.trim() !== '' &&
      this.model.trim() !== '' &&
      this.modelYear !== null &&
      this.modelYear >= 1990 &&
      this.capacity !== null &&
      this.capacity >= 1
    );
  }

  save(): void {
    if (!this.valid || this.saving()) {
      return;
    }
    this.saving.set(true);
    const body: Record<string, unknown> = {
      plateNumber: this.plateNumber.trim(),
      brand: this.brand.trim(),
      model: this.model.trim(),
      modelYear: this.modelYear,
      capacity: this.capacity,
      mileage: this.mileage ?? 0,
      inServiceDate: this.inServiceDate || null,
      maintenanceNotes: this.maintenanceNotes.trim() || null,
      fuelType: this.fuelType || null,
      color: this.color.trim() || null,
      insuranceExpiry: this.insuranceExpiry || null,
      inspectionExpiry: this.inspectionExpiry || null,
    };
    if (!this.isEdit) {
      body['status'] = this.status;
    }
    const request$ = this.isEdit
      ? this.http.put<VehicleResponse>(`/api/v1/vehicles/${this.vehicleId}`, body)
      : this.http.post<VehicleResponse>('/api/v1/vehicles', body);
    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.router.navigate(['/vehicles']);
      },
      error: () => this.saving.set(false),
    });
  }
}
