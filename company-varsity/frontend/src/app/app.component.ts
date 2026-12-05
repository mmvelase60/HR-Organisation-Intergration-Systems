import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from './core/api.service';

@Component({
  selector: 'app-root', standalone: true, imports: [RouterOutlet, RouterLink, FormsModule, NgIf],
  template: `
    <header><a routerLink="/" class="brand">SITA <span>Varsity</span></a>
      <nav><a routerLink="/">Dashboard</a><a routerLink="/courses">Courses</a><a routerLink="/students">Employee Training</a></nav>
      <button *ngIf="authenticated" (click)="logout()">Sign out</button>
    </header>
    <main>
      <section class="panel sign-in" *ngIf="!authenticated">
        <p class="eyebrow">SECURE SERVICE ACCESS</p><h1>Sign in to SITA Varsity</h1>
        <p>Use your Varsity API account. Credentials are kept in this browser tab for the session and cleared when you sign out.</p>
        <form (ngSubmit)="login()">
          <label>Username<input name="username" [(ngModel)]="username" autocomplete="username" required></label>
          <label>Password<input name="password" [(ngModel)]="password" type="password" autocomplete="current-password" required></label>
          <button type="submit" [disabled]="loading">{{loading ? 'Signing in…' : 'Sign in'}}</button>
        </form>
        <p class="error" *ngIf="error">{{error}}</p>
      </section>
      <router-outlet *ngIf="authenticated" />
    </main>`
})
export class AppComponent {
  private readonly api = inject(ApiService);
  authenticated = false;
  username = '';
  password = '';
  error = '';
  loading = false;

  constructor() {
    this.api.authenticated$.subscribe(credentials => this.authenticated = !!credentials);
    if (this.authenticated) {
      this.api.courses().subscribe({ error: () => this.api.logout() });
    }
  }

  login(): void {
    this.loading = true;
    this.error = '';
    this.api.login(this.username, this.password).subscribe({
      next: () => { this.loading = false; this.password = ''; },
      error: () => { this.loading = false; this.error = 'Sign-in failed. Check your credentials and API connection.'; }
    });
  }

  logout(): void {
    this.api.logout();
    this.password = '';
  }
}
