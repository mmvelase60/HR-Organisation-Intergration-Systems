import { Injectable } from '@angular/core';

export interface LoginSession {
  token: string;
  tokenType: string;
  expiresAt: string;
  username: string;
}

@Injectable({ providedIn: 'root' })
export class AuthSessionService {
  private readonly tokenKey = 'hcm.jwt';
  private readonly usernameKey = 'hcm.username';

  token(): string | null {
    if (typeof sessionStorage === 'undefined') return null;
    const token = sessionStorage.getItem(this.tokenKey);
    if (!token || !this.isTokenCurrent(token)) {
      this.clear();
      return null;
    }
    return token;
  }

  username(): string {
    return typeof sessionStorage === 'undefined' ? '' : sessionStorage.getItem(this.usernameKey) ?? '';
  }

  isAuthenticated(): boolean {
    return this.token() !== null;
  }

  save(session: LoginSession): void {
    sessionStorage.setItem(this.tokenKey, session.token);
    sessionStorage.setItem(this.usernameKey, session.username);
  }

  clear(): void {
    if (typeof sessionStorage === 'undefined') return;
    sessionStorage.removeItem(this.tokenKey);
    sessionStorage.removeItem(this.usernameKey);
  }

  private isTokenCurrent(token: string): boolean {
    try {
      const payload = token.split('.')[1];
      if (!payload) return false;
      const normalized = payload.replace(/-/g, '+').replace(/_/g, '/');
      const claims = JSON.parse(atob(normalized)) as { exp?: number };
      return typeof claims.exp === 'number' && claims.exp * 1000 > Date.now();
    } catch {
      return false;
    }
  }
}
