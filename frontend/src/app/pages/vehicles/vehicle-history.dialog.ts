import { HttpClient } from '@angular/common/http';
import { Component, Inject, OnInit, inject, signal } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatButtonModule } from '@angular/material/button';
import { formatDateTime } from '../../core/labels';

/** Données injectées dans la boîte de dialogue. */
interface HistoryData {
  vehicleId: number;
  plateNumber: string;
}

/** Ligne de l'historique d'un véhicule. */
interface HistoryItem {
  id: number;
  previousStatus: string | null;
  newStatus: string | null;
  mileage: number | null;
  note: string | null;
  changedAt: string;
  changedBy: string;
}

/**
 * Boîte de dialogue : historique complet d'un véhicule
 * (changements de statut, kilométrage, notes, auteur).
 */
@Component({
  selector: 'app-vehicle-history-dialog',
  template: `
    <h2 mat-dialog-title>Historique — {{ data.plateNumber }}</h2>
    <mat-dialog-content>
      @if (items().length === 0) {
        <p class="empty">Aucun événement enregistré pour ce véhicule.</p>
      }
      <ol class="timeline">
        @for (item of items(); track item.id) {
          <li>
            <span class="tl-time">{{ formatDateTime(item.changedAt) }}</span>
            <span class="tl-main">
              @if (item.newStatus) {
                <strong>{{ item.newStatus }}</strong>
                @if (item.previousStatus) {
                  <span class="muted"> (après {{ item.previousStatus }})</span>
                }
              }
              @if (item.mileage !== null) {
                <span class="mileage"> — {{ item.mileage }} km</span>
              }
            </span>
            @if (item.note) {
              <span class="tl-note">{{ item.note }}</span>
            }
            <span class="tl-by">par {{ item.changedBy }}</span>
          </li>
        }
      </ol>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-flat-button mat-dialog-close>Fermer</button>
    </mat-dialog-actions>
  `,
  styles: [
    `
      .timeline {
        list-style: none;
        margin: 0;
        padding: 0;
        border-left: 2px solid #e0e0e0;
      }
      .timeline li {
        position: relative;
        padding: 0 0 14px 18px;
      }
      .timeline li::before {
        content: '';
        position: absolute;
        left: -6px;
        top: 4px;
        width: 10px;
        height: 10px;
        border-radius: 50%;
        background: #3f51b5;
      }
      .tl-time {
        display: block;
        font-size: 12px;
        color: #757575;
      }
      .tl-main {
        font-size: 14px;
      }
      .tl-note {
        display: block;
        font-size: 13px;
        color: #616161;
      }
      .tl-by {
        font-size: 12px;
        color: #9e9e9e;
      }
      .muted {
        color: #9e9e9e;
      }
      .empty {
        color: #9e9e9e;
        text-align: center;
        padding: 24px 0;
      }
    `,
  ],
  imports: [MatDialogModule, MatListModule, MatIconModule, MatButtonModule],
})
export class VehicleHistoryDialog implements OnInit {
  private http = inject(HttpClient);

  items = signal<HistoryItem[]>([]);

  constructor(@Inject(MAT_DIALOG_DATA) public data: HistoryData) {}

  ngOnInit(): void {
    this.http
      .get<HistoryItem[]>(`/api/v1/vehicles/${this.data.vehicleId}/history`)
      .subscribe((items) => this.items.set(items));
  }

  formatDateTime = formatDateTime;
}
