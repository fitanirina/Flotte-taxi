import { HttpClient } from '@angular/common/http';
import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';

/**
 * Dialogue « Changer le mot de passe » (lot 8).
 * POST /api/v1/auth/password — aucun bouton décoratif : valider ou annuler.
 */
@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [
    FormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressBarModule,
  ],
  template: `
    <h2 mat-dialog-title>Changer le mot de passe</h2>
    <mat-dialog-content>
      @if (message) {
        <p class="dialog-message" [class.error]="isError">{{ message }}</p>
      }
      <mat-form-field appearance="outline">
        <mat-label>Mot de passe actuel</mat-label>
        <input matInput type="password" [(ngModel)]="currentPassword" autocomplete="current-password" />
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Nouveau mot de passe</mat-label>
        <input matInput type="password" [(ngModel)]="newPassword" autocomplete="new-password" />
      </mat-form-field>
      @if (saving) {
        <mat-progress-bar mode="indeterminate" />
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close type="button">Annuler</button>
      <button
        mat-flat-button
        color="primary"
        type="button"
        [disabled]="saving || !currentPassword || !newPassword"
        (click)="save()"
      >
        Enregistrer
      </button>
    </mat-dialog-actions>
  `,
  styles: [
    `
      .dialog-message {
        margin: 0 0 12px;
        padding: 8px 12px;
        background: #eef0f2;
        border-left: 3px solid #17324d;
        font-size: 13px;
      }
      .dialog-message.error {
        border-left-color: #c0392b;
        color: #c0392b;
      }
      mat-form-field {
        width: 100%;
      }
    `,
  ],
})
export class ChangePasswordDialogComponent implements OnDestroy {
  private http = inject(HttpClient);
  private dialogRef = inject(MatDialogRef<ChangePasswordDialogComponent>);

  currentPassword = '';
  newPassword = '';
  saving = false;
  message = '';
  isError = false;

  save(): void {
    if (this.saving || !this.currentPassword || !this.newPassword) {
      return;
    }
    this.saving = true;
    this.message = '';
    this.http
      .post('/api/v1/auth/password', {
        currentPassword: this.currentPassword,
        newPassword: this.newPassword,
      })
      .subscribe({
        next: () => {
          this.saving = false;
          this.dialogRef.close(true);
        },
        error: (err) => {
          this.saving = false;
          this.isError = true;
          this.message =
            err?.error?.message ?? 'Erreur lors du changement de mot de passe.';
        },
      });
  }

  ngOnDestroy(): void {
    // Rien à libérer : l'HTTP se désabonne tout seul à la destruction.
  }
}
