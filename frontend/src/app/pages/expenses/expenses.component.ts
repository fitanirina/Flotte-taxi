import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ExpenseResponse, PageResponse, VehicleResponse } from '../../core/models';
import {
  EXPENSE_CATEGORY_LABELS,
  formatDate,
  formatMga,
} from '../../core/labels';
import { ExpenseDialogComponent } from './expense-dialog.component';

/** Page Dépenses (lot 11) : dépenses d'exploitation réelles. */
@Component({
  selector: 'app-expenses',
  templateUrl: './expenses.component.html',
  styleUrl: './expenses.component.css',
  imports: [
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatDialogModule,
  ],
})
export class ExpensesComponent implements OnInit {
  private http = inject(HttpClient);
  private dialog = inject(MatDialog);

  expenses = signal<ExpenseResponse[]>([]);
  vehicles = signal<VehicleResponse[]>([]);
  loading = signal(false);

  vehicleId: number | null = null;
  category = '';
  categoryLabels = EXPENSE_CATEGORY_LABELS;
  categoryOptions = Object.keys(EXPENSE_CATEGORY_LABELS);

  formatMga = formatMga;
  formatDate = formatDate;

  ngOnInit(): void {
    this.http
      .get<PageResponse<VehicleResponse>>('/api/v1/vehicles', {
        params: { size: '200', sort: 'plateNumber,asc' },
      })
      .subscribe((page) => this.vehicles.set(page.content));
    this.load();
  }

  load(): void {
    this.loading.set(true);
    let params = new HttpParams();
    if (this.vehicleId !== null) {
      params = params.set('vehicleId', String(this.vehicleId));
    }
    if (this.category) {
      params = params.set('category', this.category);
    }
    this.http
      .get<ExpenseResponse[]>('/api/v1/expenses', { params })
      .subscribe({
        next: (list) => {
          this.expenses.set(list);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
  }

  openDialog(): void {
    this.dialog
      .open(ExpenseDialogComponent, {
        data: this.vehicleId !== null ? { vehicleId: this.vehicleId } : null,
      })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.load();
        }
      });
  }

  remove(expense: ExpenseResponse): void {
    this.http.delete(`/api/v1/expenses/${expense.id}`).subscribe({
      next: () => this.load(),
      error: () => undefined,
    });
  }

  vehicleLabel(expense: ExpenseResponse): string {
    if (!expense.vehicle) {
      return 'Générale';
    }
    return `${expense.vehicle.plateNumber} — ${expense.vehicle.brand} ${expense.vehicle.model}`;
  }
}
