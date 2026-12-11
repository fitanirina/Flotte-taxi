import { Component, computed, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { ROLE_LABELS, Role } from '../core/models';

/** Élément de menu de navigation. */
interface NavItem {
  label: string;
  icon: string;
  link: string;
  roles: Role[];
}

/**
 * Layout principal : barre latérale de navigation (filtrée par rôle),
 * barre supérieure avec utilisateur et déconnexion, zone de contenu.
 */
@Component({
  selector: 'app-layout',
  templateUrl: './layout.component.html',
  styleUrl: './layout.component.css',
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatSidenavModule,
    MatToolbarModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
  ],
})
export class LayoutComponent {
  auth = inject(AuthService);

  /** Tous les rôles ont accès. */
  private all: Role[] = ['ADMIN', 'MANAGER', 'DISPATCHER', 'USER'];
  /** Réservé aux gestionnaires de la flotte. */
  private managers: Role[] = ['ADMIN', 'MANAGER'];

  /** Menu filtrable par rôle (complet pour l'instant ; étendu aux lots 6-7). */
  items: NavItem[] = [
    { label: 'Tableau de bord', icon: 'dashboard', link: '/dashboard', roles: this.all },
    { label: 'Courses', icon: 'local_taxi', link: '/rides', roles: this.all },
    { label: 'Chauffeurs', icon: 'badge', link: '/drivers', roles: this.managers },
    { label: 'Véhicules', icon: 'directions_car', link: '/vehicles', roles: this.managers },
    { label: 'Clients', icon: 'people', link: '/clients', roles: this.managers },
    { label: 'Disponibilité', icon: 'event_available', link: '/availability', roles: this.managers },
    { label: 'Statistiques', icon: 'bar_chart', link: '/statistics', roles: this.managers },
    { label: 'Paramètres', icon: 'settings', link: '/settings', roles: ['ADMIN'] },
  ];

  /** Menu visible pour l'utilisateur connecté. */
  visibleItems = computed(() => this.items.filter((item) => this.auth.hasAnyRole(item.roles)));

  /** Libellé adapté du menu (« Mes courses » pour un client USER). */
  labelFor(item: NavItem): string {
    if (item.link === '/rides' && this.auth.role() === 'USER') {
      return 'Mes courses';
    }
    return item.label;
  }

  /** Libellé français du rôle courant. */
  roleLabel = computed(() => {
    const role = this.auth.role();
    return role ? ROLE_LABELS[role] : '';
  });

  /** Nom complet de l'utilisateur connecté. */
  displayName = computed(() => {
    const user = this.auth.user();
    return user ? `${user.firstName} ${user.lastName}`.trim() : '';
  });

  logout(): void {
    this.auth.logout();
  }
}
