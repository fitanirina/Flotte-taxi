import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { PageResponse, RideResponse } from '../../core/models';
import {
  RIDE_STATUS_LABELS,
  RIDE_TYPE_LABELS,
  formatDateTime,
  formatMga,
} from '../../core/labels';

/** Liste des courses : recherche, filtres statut/période, pagination serveur. */
@Component({
  selector: 'app-rides-list',
  templateUrl: './rides-list.component.html',
  styleUrl: './rides-list.component.css',
  imports: [
    FormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatPaginatorModule,
  ],
})
export class RidesListComponent implements OnInit {
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  rides = signal<RideResponse[]>([]);
  total = signal(0);
  page = signal(0);
  size = 20;
  loading = signal(false);

  // Filtres (appliqués avec « Rechercher »)
  q = '';
  status = '';
  rideType = '';
  from = '';
  to = '';

  /** Valeurs possibles du filtre de statut. */
  statusOptions = Object.entries(RIDE_STATUS_LABELS).map(([value, label]) => ({
    value,
    label,
  }));

  labels = RIDE_STATUS_LABELS;
  rideTypeLabels = RIDE_TYPE_LABELS;
  rideTypeOptions = Object.keys(RIDE_TYPE_LABELS);
  isAdminLike = this.auth.hasAnyRole(['ADMIN', 'MANAGER']);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    let params = new HttpParams()
      .set('page', this.page())
      .set('size', this.size)
      .set('sort', 'scheduledAt,desc');
    if (this.q.trim()) {
      params = params.set('q', this.q.trim());
    }
    if (this.status) {
      params = params.set('status', this.status);
    }
    if (this.rideType) {
      params = params.set('rideType', this.rideType);
    }
    if (this.from) {
      params = params.set('from', this.from + ':00');
    }
    if (this.to) {
      params = params.set('to', this.to + ':00');
    }
    this.http
      .get<PageResponse<RideResponse>>('/api/v1/rides', { params })
      .subscribe({
        next: (page) => {
          this.rides.set(page.content);
          this.total.set(page.totalElements);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
  }

  /** Applique les filtres depuis le début de la liste. */
  search(): void {
    this.page.set(0);
    this.load();
  }

  onPage(event: PageEvent): void {
    this.page.set(event.pageIndex);
    this.size = event.pageSize;
    this.load();
  }

  /** Libellé français d'un statut. */
  statusLabel(status: string): string {
    return this.labels[status] ?? status;
  }

  /** Classe CSS du pastille de statut. */
  statusClass(status: string): string {
    return `chip chip-${status}`;
  }

  formatDateTime = formatDateTime;
  formatMga = formatMga;
}
