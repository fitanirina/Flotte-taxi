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
import { DriverResponse, VehicleResponse } from '../../core/models';

/**
 * Création / édition d'un chauffeur (POST ou PUT /api/v1/drivers).
 * La route /drivers/new crée, /drivers/{id}/edit met à jour.
 */
@Component({
  selector: 'app-driver-form',
  templateUrl: './driver-form.component.html',
  styleUrl: './driver-form.component.css',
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
export class DriverFormComponent implements OnInit {
  private http = inject(HttpClient);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  driverId: number | null = null;
  vehicles = signal<VehicleResponse[]>([]);
  saving = signal(false);
  loaded = signal(false);

  // Formulaire
  firstName = '';
  lastName = '';
  phone = '';
  address = '';
  licenseNumber = '';
  licenseExpiryDate = '';
  hireDate = '';
  status = 'DISPONIBLE';
  photoUrl = '';
  vehicleId: number | null = null;
  sector = '';
  licenseCategory = '';
  licenseCategories = ['B', 'C', 'D'];

  get isEdit(): boolean {
    return this.driverId !== null;
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.driverId = idParam ? Number(idParam) : null;

    // Véhicules disponibles à associer (y compris le véhicule courant)
    this.http
      .get<{ content: VehicleResponse[] }>('/api/v1/vehicles', {
        params: { size: '200', sort: 'plateNumber,asc' },
      })
      .subscribe((page) => this.vehicles.set(page.content));

    if (this.isEdit) {
      this.http.get<DriverResponse>(`/api/v1/drivers/${this.driverId}`).subscribe({
        next: (driver) => {
          this.firstName = driver.firstName;
          this.lastName = driver.lastName;
          this.phone = driver.phone;
          this.address = driver.address ?? '';
          this.licenseNumber = driver.licenseNumber;
          this.licenseExpiryDate = driver.licenseExpiryDate ?? '';
          this.hireDate = ''; // l'embauche n'est modifiable qu'à la création
          this.photoUrl = driver.photoUrl ?? '';
          this.vehicleId = driver.vehicle?.id ?? null;
          this.sector = driver.sector ?? '';
          this.licenseCategory = driver.licenseCategory ?? '';
          this.loaded.set(true);
        },
        error: () => this.router.navigate(['/drivers']),
      });
    } else {
      this.loaded.set(true);
    }
  }

  get valid(): boolean {
    return (
      this.firstName.trim() !== '' &&
      this.lastName.trim() !== '' &&
      this.phone.trim() !== '' &&
      this.licenseNumber.trim() !== '' &&
      this.licenseExpiryDate !== '' &&
      (this.isEdit || this.hireDate !== '')
    );
  }

  save(): void {
    if (!this.valid || this.saving()) {
      return;
    }
    this.saving.set(true);
    const body: Record<string, unknown> = {
      firstName: this.firstName.trim(),
      lastName: this.lastName.trim(),
      phone: this.phone.trim(),
      address: this.address.trim() || null,
      licenseNumber: this.licenseNumber.trim(),
      licenseExpiryDate: this.licenseExpiryDate,
      photoUrl: this.photoUrl.trim() || null,
      vehicleId: this.vehicleId,
      sector: this.sector.trim() || null,
      licenseCategory: this.licenseCategory || null,
    };
    if (!this.isEdit) {
      body['hireDate'] = this.hireDate;
      body['status'] = this.status;
    }
    const request$ = this.isEdit
      ? this.http.put<DriverResponse>(`/api/v1/drivers/${this.driverId}`, body)
      : this.http.post<DriverResponse>('/api/v1/drivers', body);
    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.router.navigate(['/drivers']);
      },
      error: () => this.saving.set(false),
    });
  }
}
