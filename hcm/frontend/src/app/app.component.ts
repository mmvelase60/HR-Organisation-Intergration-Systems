import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({ selector: 'app-root', standalone: true, imports: [RouterLink, RouterLinkActive, RouterOutlet], template: `
  <header class="topbar"><a routerLink="/dashboard" class="brand"><span class="brand-mark">S</span><span class="brand-copy"><strong>SITA HCM</strong><small>Employee lifecycle management</small></span></a><nav aria-label="Main navigation"><a routerLink="/dashboard" routerLinkActive="active" [routerLinkActiveOptions]="{exact: true}">Dashboard</a><a routerLink="/employees" routerLinkActive="active">Employees</a></nav><span class="topbar-context">PEOPLE OPERATIONS</span></header>
  <main class="page"><router-outlet/></main>
  <footer class="app-footer"><span>SITA HCM · Employee Lifecycle Management</span><span>People operations portal</span></footer>` })
export class AppComponent {}
