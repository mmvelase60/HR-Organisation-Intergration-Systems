import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { ApiService } from './api.service';
import { AuthSessionService, LoginSession } from './auth-session.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = inject(ApiService);
  private readonly session = inject(AuthSessionService);

  login(username: string, password: string): Observable<LoginSession> {
    return this.api.login(username, password).pipe(tap(result => this.session.save(result)));
  }

  logout(): void {
    this.session.clear();
  }
}
