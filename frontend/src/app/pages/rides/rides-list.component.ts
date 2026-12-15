import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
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
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  rides = signal<RideResponse[]>([]);
  total = signal(0);
  page = signal(0);
  size = 20;
  loading = signal(false);
  /** Filtre « historique » posé depuis une fiche (chauffeur/client/véhicule). */
  historyFilter: { kind: 'driver' | 'client' | 'vehicle'; id: number; label: string } | null = null;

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
    // Arrivée depuis « Historique » d'une fiche : ?driverId= / ?clientId= / ?vehicleId=
    const qp = this.route.snapshot.queryParamMap;
    const driverId = qp.get('driverId');
    const clientId = qp.get('clientId');
    const vehicleId = qp.get('vehicleId');
    if (driverId) {
      this.historyFilter = {
        kind: 'driver',
        id: Number(driverId),
        label: qp.get('driverLabel') ?? `chauffeur #${driverId}`,
      };
    } else if (clientId) {
      this.historyFilter = {
        kind: 'client',
        id: Number(clientId),
        label: qp.get('clientLabel') ?? `client #${clientId}`,
      };
    } else if (vehicleId) {
      this.historyFilter = {
        kind: 'vehicle',
        id: Number(vehicleId),
        label: qp.get('vehicleLabel') ?? `véhicule #${vehicleId}`,
      };
    }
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
    if (this.historyFilter) {
      params = params.set(`${this.historyFilter.kind}Id`, this.historyFilter.id);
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

  /** Retire le filtre « historique » et rejoint la liste complète. */
  clearHistory(): void {
    this.historyFilter = null;
    this.router.navigate(['/rides']);
    this.search();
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
