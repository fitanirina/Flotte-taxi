import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import {
  NavigationEnd,
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet,
} from '@angular/router';
import { Observable, Subscription, filter, forkJoin, map } from 'rxjs';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { AuthService } from '../core/auth.service';
import {
  ClientResponse,
  DriverResponse,
  PageResponse,
  RideResponse,
  ROLE_LABELS,
  Role,
  VehicleResponse,
} from '../core/models';
import { ChangePasswordDialogComponent } from './change-password-dialog.component';

type NavItem = { label: string; icon: string; path: string; roles: string[] };
type SearchResult = { icon: string; label: string; path: string };

const ALL: string[] = ['ADMIN', 'MANAGER', 'DISPATCHER', 'USER'];
const OPS: string[] = ['ADMIN', 'MANAGER'];
const DISPATCH: string[] = ['ADMIN', 'MANAGER', 'DISPATCHER'];

/**
 * Coquille applicative (lot 8 FLOTTA) :
 *  - barre latérale bleu nuit RÉDUCTIBLE (mémorisée en localStorage)
 *  - recherche globale (chauffeurs, véhicules, courses, clients — filtrée par rôle)
 *  - cloche d'alertes (données réelles : courses en attente, permis, maintenance)
 *  - menu profil (identité réelle, changement de mot de passe, déconnexion)
 * Aucun bouton décoratif.
 */
@Component({
  selector: 'app-layout',
  templateUrl: './layout.component.html',
  styleUrl: './layout.component.css',
  imports: [
    ReactiveFormsModule,
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
  ],
})
export class LayoutComponent implements OnInit, OnDestroy {
  private http = inject(HttpClient);
  private auth = inject(AuthService);
  private router = inject(Router);
  private dialog = inject(MatDialog);

  /** Utilisateur connecté (signal réactif). */
  user = this.auth.user;

  mobileOpen = false;
  collapsed = localStorage.getItem('flotta.collapsed') === '1';

  nav: NavItem[] = [
    { label: 'Tableau de bord', icon: 'dashboard', path: '/dashboard', roles: ALL },
    { label: 'Courses', icon: 'local_taxi', path: '/rides', roles: ALL },
    { label: 'Planning', icon: 'calendar_month', path: '/planning', roles: ALL },
    { label: 'Chauffeurs', icon: 'badge', path: '/drivers', roles: OPS },
    { label: 'Véhicules', icon: 'directions_car', path: '/vehicles', roles: OPS },
    { label: 'Clients', icon: 'people', path: '/clients', roles: OPS },
    { label: 'Paiements', icon: 'payments', path: '/payments', roles: DISPATCH },
    { label: 'Dépenses', icon: 'receipt_long', path: '/expenses', roles: OPS },
    { label: 'Maintenance', icon: 'build', path: '/maintenance', roles: OPS },
    { label: 'Disponibilité', icon: 'event_available', path: '/availability', roles: OPS },
    { label: 'Statistiques', icon: 'bar_chart', path: '/statistics', roles: OPS },
    { label: 'Paramètres', icon: 'settings', path: '/settings', roles: ['ADMIN'] },
  ];

  // --- Cloche (alertes réelles) ----------------------------------------
  bellItems: SearchResult[] = [];

  get bellCount(): number {
    return this.bellItems.length;
  }

  // --- Recherche globale ------------------------------------------------
  searchCtrl = new FormControl('', { nonNullable: true });
  results: SearchResult[] = [];
  searchOpen = false;
  searching = false;
  private searchSub?: Subscription;
  private bellSub?: Subscription;

  ngOnInit(): void {
    this.loadBell();
    this.searchSub = this.searchCtrl.valueChanges
      .pipe(debounceTime(300), distinctUntilChanged())
      .subscribe((value) => this.search(value));
    this.bellSub = this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe(() => this.loadBell());
  }

  ngOnDestroy(): void {
    this.searchSub?.unsubscribe();
    this.bellSub?.unsubscribe();
  }

  // --- Menu latéral -----------------------------------------------------
  visibleNav(): NavItem[] {
    return this.nav.filter((item) => this.auth.hasAnyRole(item.roles as Role[]));
  }

  toggleCollapse(): void {
    this.collapsed = !this.collapsed;
    localStorage.setItem('flotta.collapsed', this.collapsed ? '1' : '0');
  }

  go(path: string): void {
    this.router.navigate([path]);
    this.searchOpen = false;
  }

  // --- Identité ---------------------------------------------------------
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

  logout(): void {
    this.auth.logout();
  }

  openPassword(): void {
    this.dialog.open(ChangePasswordDialogComponent);
  }

  // --- Cloche : données réelles ----------------------------------------
  private loadBell(): void {
    if (!this.auth.isLoggedIn()) {
      this.bellItems = [];
      return;
    }
    const items: SearchResult[] = [];
    const requests: Observable<unknown>[] = [];

    // Courses en attente d'attribution (visibilité filtrée côté serveur)
    requests.push(
      this.http
        .get<PageResponse<RideResponse>>('/api/v1/rides', {
          params: { status: 'EN_ATTENTE', size: 1 },
        })
        .pipe(
          map((page) => {
            if (page.totalElements > 0) {
              items.push({
                icon: 'hourglass_empty',
                label: `${page.totalElements} course(s) en attente d'attribution`,
                path: '/rides',
              });
            }
          }),
        ),
    );

    // Chauffeurs et véhicules : rôles opérationnels uniquement
    if (this.auth.hasAnyRole(['ADMIN', 'MANAGER'])) {
      requests.push(
        this.http
          .get<PageResponse<DriverResponse>>('/api/v1/drivers', {
            params: { licenseStatus: 'EXPIRING_SOON', size: 1 },
          })
          .pipe(
            map((page) => {
              if (page.totalElements > 0) {
                items.push({
                  icon: 'badge',
                  label: `${page.totalElements} permis à renouveler`,
                  path: '/drivers',
                });
              }
            }),
          ),
      );
      requests.push(
        this.http
          .get<PageResponse<VehicleResponse>>('/api/v1/vehicles', {
            params: { status: 'MAINTENANCE', size: 1 },
          })
          .pipe(
            map((page) => {
              if (page.totalElements > 0) {
                items.push({
                  icon: 'build',
                  label: `${page.totalElements} véhicule(s) en maintenance`,
                  path: '/vehicles',
                });
              }
            }),
          ),
      );
    }

    forkJoin(requests).subscribe({
      next: () => (this.bellItems = items),
      error: () => (this.bellItems = items),
    });
  }

  // --- Recherche globale ------------------------------------------------
  private search(raw: string): void {
    const term = raw.trim().toLowerCase();
    if (term.length < 2) {
      this.results = [];
      this.searchOpen = false;
      this.searching = false;
      return;
    }
    this.searching = true;
    const params: HttpParams = new HttpParams().set('q', term).set('size', '5');
    const requests: Observable<SearchResult[]>[] = [];

    if (this.auth.hasAnyRole(['ADMIN', 'MANAGER'])) {
      requests.push(
        this.http
          .get<PageResponse<DriverResponse>>('/api/v1/drivers', { params })
          .pipe(
            map((page) =>
              page.content.map((d) => ({
                icon: 'badge',
                label: `${d.firstName} ${d.lastName} — chauffeur`,
                path: '/drivers',
              })),
            ),
          ),
      );
      requests.push(
        this.http
          .get<PageResponse<VehicleResponse>>('/api/v1/vehicles', { params })
          .pipe(
            map((page) =>
              page.content.map((v) => ({
                icon: 'directions_car',
                label: `${v.brand} ${v.model} · ${v.plateNumber} — véhicule`,
                path: '/vehicles',
              })),
            ),
          ),
      );
    }
    requests.push(
      this.http
        .get<PageResponse<RideResponse>>('/api/v1/rides', { params })
        .pipe(
          map((page) =>
            page.content.map((r) => ({
              icon: 'local_taxi',
              label: `${r.reference} · ${r.departureAddress} → ${r.destinationAddress}`,
              path: '/rides',
            })),
          ),
        ),
    );
    if (this.auth.hasAnyRole(['ADMIN', 'MANAGER'])) {
      requests.push(
        this.http
          .get<PageResponse<ClientResponse>>('/api/v1/clients', { params })
          .pipe(
            map((page) =>
              page.content.map((c) => ({
                icon: 'groups',
                label: `${c.companyName || c.firstName + ' ' + c.lastName} — client`,
                path: '/clients',
              })),
            ),
          ),
      );
    }

    forkJoin(requests).subscribe({
      next: (groups) => {
        this.results = groups.flat().slice(0, 12);
        this.searching = false;
        this.searchOpen = true;
      },
      error: () => {
        this.results = [];
        this.searching = false;
        this.searchOpen = false;
      },
    });
  }

  pickResult(result: SearchResult): void {
    this.searchCtrl.setValue('');
    this.results = [];
    this.searchOpen = false;
    this.router.navigate([result.path]);
  }

  onSearchFocus(): void {
    if (this.results.length > 0) {
      this.searchOpen = true;
    }
  }

  closeSearchDelayed(): void {
    // Laisse le temps au clic (mousedown) de traiter le résultat.
    setTimeout(() => (this.searchOpen = false), 150);
  }
}
