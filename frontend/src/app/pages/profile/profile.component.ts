import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../../core/auth.service';
import { ROLE_LABELS, Role } from '../../core/models';
import { ChangePasswordDialogComponent } from '../../layout/change-password-dialog.component';

/**
 * Page « Mon profil » (lot 8 FLOTTA) : identité réelle du compte
 * connecté + accès au changement de mot de passe. Aucune donnée fictive.
 */
@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css',
  imports: [MatCardModule, MatButtonModule, MatIconModule],
})
export class ProfileComponent {
  private auth = inject(AuthService);
  private dialog = inject(MatDialog);

  user = this.auth.user;

  displayName(): string {
    const u = this.user();
    if (!u) return '';
    if (u.fullName) return u.fullName;
    const parts = [u.firstName, u.lastName].filter(Boolean);
    return parts.length ? parts.join(' ') : u.username;
  }

  initials(): string {
    const name = this.displayName().trim();
    if (!name) return '?';
    const words = name.split(/\s+/);
    return (words[0][0] + (words[1]?.[0] ?? '')).toUpperCase();
  }

  roleName(): string {
    const role = this.user()?.role;
    return role ? (ROLE_LABELS[role as Role] ?? role) : '';
  }

  openPassword(): void {
    this.dialog.open(ChangePasswordDialogComponent);
  }
}
