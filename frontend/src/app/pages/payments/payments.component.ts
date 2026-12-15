import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { RouterLink } from '@angular/router';
import { PageResponse, PaymentResponse } from '../../core/models';
import {
  MOBILE_MONEY_LABELS,
  PAYMENT_METHOD_LABELS,
  formatDateTime,
  formatMga,
} from '../../core/labels';
import { PaymentDialogComponent } from './payment-dialog.component';

/**
 * Page Paiements (lot 10) : liste des enregistrements manuels +
 * enregistrement d'un paiement reçu. Aucune transaction externe.
 */
@Component({
  selector: 'app-payments',
  templateUrl: './payments.component.html',
  styleUrl: './payments.component.css',
  imports: [
    FormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatDialogModule,
  ],
})
export class PaymentsComponent implements OnInit {
  private http = inject(HttpClient);
  private dialog = inject(MatDialog);

  payments = signal<PaymentResponse[]>([]);
  loading = signal(false);

  method = '';
  methodLabels = PAYMENT_METHOD_LABELS;
  operatorLabels = MOBILE_MONEY_LABELS;
  methodOptions = Object.keys(PAYMENT_METHOD_LABELS);

  formatMga = formatMga;
  formatDateTime = formatDateTime;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    let params = new HttpParams().set('size', '50').set('sort', 'receivedAt,desc');
    if (this.method) {
      params = params.set('method', this.method);
    }
    this.http
      .get<PageResponse<PaymentResponse>>('/api/v1/payments', { params })
      .subscribe({
        next: (page) => {
          this.payments.set(page.content);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
  }

  openDialog(): void {
    this.dialog
      .open(PaymentDialogComponent)
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.load();
        }
      });
  }
}
