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
import { ClientResponse, PageResponse } from '../../core/models';
import { CLIENT_STATUS_LABELS } from '../../core/labels';

/** Liste des clients : recherche, filtre actif/inactif, désactivation. */
@Component({
  selector: 'app-clients-list',
  templateUrl: './clients-list.component.html',
  styleUrl: './clients-list.component.css',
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
export class ClientsListComponent implements OnInit {
  private http = inject(HttpClient);
  private router = inject(Router);

  clients = signal<ClientResponse[]>([]);
  total = signal(0);
  page = signal(0);
  size = 20;

  q = '';
  status = '';

  statusOptions = Object.entries(CLIENT_STATUS_LABELS).map(([value, label]) => ({
    value,
    label,
  }));
  labels = CLIENT_STATUS_LABELS;

  /** Historique des courses du client (filtre serveur réel). */
  history(client: ClientResponse): void {
    this.router.navigate(['/rides'], {
      queryParams: {
        clientId: client.id,
        clientLabel: this.displayName(client),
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
      .set('sort', 'id');
    if (this.q.trim()) {
      params = params.set('q', this.q.trim());
    }
    if (this.status) {
      params = params.set('status', this.status);
    }
    this.http
      .get<PageResponse<ClientResponse>>('/api/v1/clients', { params })
      .subscribe((page) => {
        this.clients.set(page.content);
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

  /** Désactivation logique (DELETE → statut INACTIF). */
  deactivate(client: ClientResponse): void {
    const name = client.companyName || `${client.firstName} ${client.lastName}`;
    if (!confirm(`Désactiver le client ${name} ? (opération réversible)`)) {
      return;
    }
    this.http.delete(`/api/v1/clients/${client.id}`).subscribe({
      next: () => this.load(),
      error: () => undefined,
    });
  }

  restore(client: ClientResponse): void {
    this.http
      .post<ClientResponse>(`/api/v1/clients/${client.id}/restore`, {})
      .subscribe(() => this.load());
  }

  displayName(client: ClientResponse): string {
    return client.companyName || `${client.firstName} ${client.lastName}`;
  }

  statusClass(status: string): string {
    return `chip chip-${status}`;
  }
}
