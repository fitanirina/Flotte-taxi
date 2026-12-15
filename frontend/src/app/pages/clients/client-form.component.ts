import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { ClientResponse } from '../../core/models';

/** Création / édition d'un client (POST ou PUT /api/v1/clients). */
@Component({
  selector: 'app-client-form',
  templateUrl: './client-form.component.html',
  styleUrl: './client-form.component.css',
  imports: [
    FormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
  ],
})
export class ClientFormComponent implements OnInit {
  private http = inject(HttpClient);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  clientId: number | null = null;
  saving = signal(false);
  loaded = signal(false);

  firstName = '';
  lastName = '';
  companyName = '';
  phone = '';
  email = '';
  address = '';
  sector = '';
  notes = '';

  get isEdit(): boolean {
    return this.clientId !== null;
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    this.clientId = idParam ? Number(idParam) : null;
    if (this.isEdit) {
      this.http.get<ClientResponse>(`/api/v1/clients/${this.clientId}`).subscribe({
        next: (client) => {
          this.firstName = client.firstName ?? '';
          this.lastName = client.lastName ?? '';
          this.companyName = client.companyName ?? '';
          this.phone = client.phone;
          this.email = client.email ?? '';
          this.address = client.address ?? '';
          this.sector = client.sector ?? '';
          this.notes = client.notes ?? '';
          this.loaded.set(true);
        },
        error: () => this.router.navigate(['/clients']),
      });
    } else {
      this.loaded.set(true);
    }
  }

  /** Téléphone obligatoire + au moins un nom ou une raison sociale. */
  get valid(): boolean {
    return (
      this.phone.trim() !== '' &&
      (this.firstName.trim() !== '' ||
        this.lastName.trim() !== '' ||
        this.companyName.trim() !== '')
    );
  }

  save(): void {
    if (!this.valid || this.saving()) {
      return;
    }
    this.saving.set(true);
    const body = {
      firstName: this.firstName.trim() || null,
      lastName: this.lastName.trim() || null,
      companyName: this.companyName.trim() || null,
      phone: this.phone.trim(),
      email: this.email.trim() || null,
      address: this.address.trim() || null,
      sector: this.sector.trim() || null,
      notes: this.notes.trim() || null,
    };
    const request$ = this.isEdit
      ? this.http.put<ClientResponse>(`/api/v1/clients/${this.clientId}`, body)
      : this.http.post<ClientResponse>('/api/v1/clients', body);
    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.router.navigate(['/clients']);
      },
      error: () => this.saving.set(false),
    });
  }
}
