import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { DriverResponse, PageResponse } from '../../core/models';
import {
  DRIVER_STATUS_LABELS,
  LICENSE_FILTERS,
  formatDate,
} from '../../core/labels';

/** Liste des chauffeurs : recherche, filtres, pagination, statuts, archivage. */
@Component({
  selector: 'app-drivers-list',
  templateUrl: './drivers-list.component.html',
  styleUrl: './drivers-list.component.css',
  imports: [
    FormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule,
    MatButtonModule,
    MatIconModule,
    MatPaginatorModule,
  ],
})
export class DriversListComponent implements OnInit {
  private http = inject(HttpClient);
  private router = inject(Router);

  drivers = signal<DriverResponse[]>([]);
  total = signal(0);
  page = signal(0);
  size = 20;

  q = '';
  status = '';
  license = '';
  archived = false;

  statusOptions = Object.entries(DRIVER_STATUS_LABELS).map(([value, label]) => ({
    value,
    label,
  }));
  licenseOptions = LICENSE_FILTERS;
  labels = DRIVER_STATUS_LABELS;
  formatDate = formatDate;

  /** Historique des courses du chauffeur (filtre serveur réel). */
  history(driver: DriverResponse): void {
    this.router.navigate(['/rides'], {
      queryParams: {
        driverId: driver.id,
        driverLabel: `${driver.firstName} ${driver.lastName}`,
      },
    });
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    let params = new HttpParams()
      .set('page', this.page())
      .set('size', this.size)
      .set('sort', 'id')
      .set('archived', String(this.archived));
    if (this.q.trim()) {
      params = params.set('q', this.q.trim());
    }
    if (this.status) {
      params = params.set('status', this.status);
    }
    if (this.license) {
      params = params.set('license', this.license);
    }
    this.http
      .get<PageResponse<DriverResponse>>('/api/v1/drivers', { params })
      .subscribe((page) => {
        this.drivers.set(page.content);
        this.total.set(page.totalElements);
      });
  }

  search(): void {
    this.page.set(0);
    this.load();
  }

  onPage(event: PageEvent): void {
    this.page.set(event.pageIndex);
    this.size = event.pageSize;
    this.load();
  }

  /** Change le statut d'un chauffeur (PATCH /drivers/{id}/status). */
  changeStatus(driver: DriverResponse, status: string): void {
    this.http
      .patch<DriverResponse>(`/api/v1/drivers/${driver.id}/status`, { status })
      .subscribe(() => this.load());
  }

  /** Archivage logique (DELETE) — interdit si course en cours (409 géré). */
  archive(driver: DriverResponse): void {
    const name = `${driver.firstName} ${driver.lastName}`;
    if (!confirm(`Archiver le chauffeur ${name} ? (opération réversible)`)) {
      return;
    }
    this.http.delete(`/api/v1/drivers/${driver.id}`).subscribe({
      next: () => this.load(),
      error: () => undefined, // message affiché par l'intercepteur
    });
  }

  /** Restauration d'un chauffeur archivé. */
  restore(driver: DriverResponse): void {
    this.http
      .post<DriverResponse>(`/api/v1/drivers/${driver.id}/restore`, {})
      .subscribe(() => this.load());
  }

  statusClass(status: string): string {
    return `chip chip-${status}`;
  }

  /** Date du jour au format ISO (comparaison lexicographique des dates). */
  today(): string {
    return new Date().toISOString().slice(0, 10);
  }
}
