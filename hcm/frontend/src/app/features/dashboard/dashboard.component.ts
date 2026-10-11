import { Component, inject } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService, DashboardSummary, Employee } from '../../core/api.service';

@Component({ selector: 'app-dashboard', standalone: true, imports: [DatePipe, NgFor, NgIf, RouterLink], template: `
  <section><div class="section-heading dashboard-heading"><div><p class="eyebrow">HCM OPERATIONS</p><h1>Employee lifecycle</h1><p class="muted">A clear view of your workforce, new joiners and onboarding progress.</p></div><a class="button button-dark" routerLink="/employees/new">+ Add a joiner</a></div>
    <div *ngIf="loading" class="panel state">Loading workforce summary…</div><div *ngIf="error" class="notice error" role="alert">{{error}} <button type="button" class="text-button" (click)="load()">Try again</button></div>
    <ng-container *ngIf="summary as s"><div class="cards"><article class="card card-primary"><span class="metric-label">Total employees</span><strong>{{s.totalEmployees}}</strong><small>Across all lifecycle stages</small></article><article class="card"><span class="metric-label">New joiners</span><strong>{{s.joiners}}</strong><small>Ready to begin onboarding</small></article><article class="card"><span class="metric-label">In onboarding</span><strong>{{s.onboarding}}</strong><small>Currently progressing</small></article><article class="card"><span class="metric-label">Active</span><strong>{{s.active}}</strong><small>On the team</small></article><article class="card"><span class="metric-label">On hold</span><strong>{{s.onHold}}</strong><small>Needs attention</small></article></div><div class="panel completed-strip"><div><span class="completion-icon">✓</span><div><strong>{{s.completedOnboarding}} onboarding journeys completed</strong><p>Employees who have completed every onboarding checklist task.</p></div></div><a routerLink="/employees" [queryParams]="{status: 'ONBOARDING'}">View onboarding employees <span aria-hidden="true">→</span></a></div></ng-container>
    <div class="panel recent-panel"><div class="section-heading"><div><p class="eyebrow">WORKFORCE</p><h2>Employee records</h2></div><a class="row-link" routerLink="/employees">View all employees <span aria-hidden="true">→</span></a></div>
      <div *ngIf="recentLoading" class="muted">Loading employees…</div><div *ngIf="recentError" class="notice error">{{recentError}}</div><div *ngIf="!recentLoading && !recentError && !recentEmployees.length" class="empty-inline">No employee records yet. <a routerLink="/employees/new">Add your first joiner</a></div>
      <div *ngIf="!recentLoading && recentEmployees.length" class="table-wrap"><table><thead><tr><th>Employee</th><th>Department</th><th>Join date</th><th>Status</th><th></th></tr></thead><tbody><tr *ngFor="let e of recentEmployees"><td><strong>{{e.firstName}} {{e.lastName}}</strong><small>{{e.employeeNumber}} · {{e.jobTitle}}</small></td><td>{{e.department}}</td><td>{{e.joinDate | date:'d MMM y'}}</td><td><span class="status" [attr.data-status]="e.status">{{statusLabel(e.status)}}</span></td><td><a class="row-link" [routerLink]="['/employees', e.employeeNumber]">View <span aria-hidden="true">→</span></a></td></tr></tbody></table></div>
    </div>
  </section>` })
export class DashboardComponent {
  private readonly api = inject(ApiService);
  summary?: DashboardSummary;
  recentEmployees: Employee[] = [];
  loading = true;
  recentLoading = true;
  error = '';
  recentError = '';
  constructor() { this.load(); }
  load(): void { this.loading = true; this.recentLoading = true; this.error = ''; this.recentError = ''; forkJoin({ summary: this.api.dashboard(), employees: this.api.employees() }).subscribe({ next: data => { this.summary = data.summary; this.recentEmployees = data.employees.slice(0, 5); this.loading = false; this.recentLoading = false; }, error: () => { this.loading = false; this.recentLoading = false; this.error = 'The workforce summary could not be loaded. Check that the HCM service is running.'; } }); }
  statusLabel(status: string): string { return status.replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, letter => letter.toUpperCase()); }
}
