import { Component, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { AuthSessionService } from './core/auth-session.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [NgIf, RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <header *ngIf="session.isAuthenticated()" class="topbar">
      <a routerLink="/dashboard" class="brand"><span class="brand-mark">S</span><span class="brand-copy"><strong>SITA HCM</strong><small>Employee lifecycle management</small></span></a>
      <nav aria-label="Main navigation"><a routerLink="/dashboard" routerLinkActive="active" [routerLinkActiveOptions]="{exact: true}">Dashboard</a><a routerLink="/employees" routerLinkActive="active">Employees</a></nav>
      <div class="user-menu"><span class="topbar-context">{{session.username()}}</span><button type="button" class="logout-button" (click)="signOut()">Sign out</button></div>
    </header>
    <main [class.page]="session.isAuthenticated()" [class.login-shell]="!session.isAuthenticated()"><router-outlet/></main>
    <footer *ngIf="session.isAuthenticated()" class="app-footer"><span>SITA HCM · Employee Lifecycle Management</span><span>People operations portal</span></footer>
  `
})
export class AppComponent {
  readonly session = inject(AuthSessionService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  signOut(): void {
    this.auth.logout();
    void this.router.navigate(['/login']);
  }
}
