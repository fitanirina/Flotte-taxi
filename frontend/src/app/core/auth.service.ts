import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { AuthUser, LoginResponse, Role } from './models';

const ACCESS_KEY = 'flotte.accessToken';
const REFRESH_KEY = 'flotte.refreshToken';
const USER_KEY = 'flotte.user';

/**
 * Service d'authentification : connexion, jetons JWT (localStorage),
 * état utilisateur réactif, rôles, rafraîchissement du jeton.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  /** Utilisateur connecté (null si déconnecté) — signal réactif. */
  user = signal<AuthUser | null>(this.readUser());

  /** Vrai si un utilisateur est connecté. */
  isLoggedIn = computed(() => this.user() !== null);

  /** Rôle de l'utilisateur courant. */
  role = computed<Role | null>(() => this.user()?.role ?? null);

  /** POST /auth/login → stocke les jetons et l'utilisateur. */
  login(username: string, password: string): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>('/api/v1/auth/login', { username, password })
      .pipe(tap((res) => this.store(res)));
  }

  /** Déconnecte l'utilisateur et revient à la page de connexion. */
  logout(): void {
    localStorage.removeItem(ACCESS_KEY);
    localStorage.removeItem(REFRESH_KEY);
    localStorage.removeItem(USER_KEY);
    this.user.set(null);
    this.router.navigate(['/login']);
  }

  /** Vrai si l'utilisateur courant possède un des rôles indiqués. */
  hasAnyRole(roles: Role[]): boolean {
    const current = this.role();
    return current !== null && roles.includes(current);
  }

  getToken(): string | null {
    return localStorage.getItem(ACCESS_KEY);
  }

  getRefreshToken(): string | null {
    return localStorage.getItem(REFRESH_KEY);
  }

  /** POST /auth/refresh → nouveaux jetons (appelé par l'intercepteur sur 401). */
  refresh(): Observable<LoginResponse> {
    const refreshToken = this.getRefreshToken();
    if (!refreshToken) {
      throw new Error('Aucun jeton de rafraîchissement');
    }
    return this.http
      .post<LoginResponse>('/api/v1/auth/refresh', { refreshToken })
      .pipe(tap((res) => this.store(res)));
  }

  private store(res: LoginResponse): void {
    localStorage.setItem(ACCESS_KEY, res.accessToken);
    localStorage.setItem(REFRESH_KEY, res.refreshToken);
    localStorage.setItem(USER_KEY, JSON.stringify(res.user));
    this.user.set(res.user);
  }

  private readUser(): AuthUser | null {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as AuthUser;
    } catch {
      return null;
    }
  }
}
