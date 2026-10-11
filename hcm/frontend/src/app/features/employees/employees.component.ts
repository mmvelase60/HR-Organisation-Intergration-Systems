import { Component, inject } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ActivatedRoute } from '@angular/router';
import { ApiService, Employee, EmployeeStatus } from '../../core/api.service';

@Component({
  selector: 'app-employees', standalone: true,
  imports: [DatePipe, NgFor, NgIf, FormsModule, RouterLink],
  template: `
    <section>
      <div class="section-heading"><div><p class="eyebrow">EMPLOYEE RECORDS</p><h1>Employees &amp; Joiners</h1><p class="muted">Search and manage employee records and lifecycle status.</p></div><a class="button" routerLink="/employees/new">+ New joiner</a></div>
      <div class="toolbar panel"><label class="search-field">Search employees<input [(ngModel)]="query" (ngModelChange)="applyFilters()" placeholder="Name, employee number, email or department"></label><label>Status<select [(ngModel)]="statusFilter" (ngModelChange)="applyFilters()"><option value="ALL">All statuses</option><option *ngFor="let status of statuses" [value]="status">{{statusLabel(status)}}</option></select></label><span class="result-count">{{filteredEmployees.length}} records</span></div>
      <div *ngIf="loading" class="panel state">Loading employee records…</div>
      <div *ngIf="error" class="notice error" role="alert">{{error}} <button type="button" class="text-button" (click)="load()">Try again</button></div>
      <div *ngIf="!loading && !error && filteredEmployees.length === 0" class="panel state"><strong>No employees found</strong><span>{{employees.length ? 'Try changing your search or status filter.' : 'Create a new joiner to get started.'}}</span><a *ngIf="!employees.length" routerLink="/employees/new" class="button">Create first joiner</a></div>
      <div *ngIf="!loading && !error && filteredEmployees.length" class="panel table-wrap"><table><thead><tr><th>Employee</th><th>Employee no.</th><th>Department</th><th>Join date</th><th>Status</th><th></th></tr></thead><tbody><tr *ngFor="let e of filteredEmployees"><td><strong>{{e.firstName}} {{e.lastName}}</strong><small>{{e.jobTitle}} · {{e.email}}</small></td><td>{{e.employeeNumber}}</td><td>{{e.department}}</td><td>{{e.joinDate | date:'d MMM y'}}</td><td><span class="status" [attr.data-status]="e.status">{{statusLabel(e.status)}}</span></td><td><a class="row-link" [routerLink]="['/employees', e.employeeNumber]">View record <span aria-hidden="true">→</span></a></td></tr></tbody></table></div>
    </section>`
})
export class EmployeesComponent {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  readonly statuses: EmployeeStatus[] = ['JOINER', 'ONBOARDING', 'ACTIVE', 'ON_HOLD', 'EXITED'];
  employees: Employee[] = [];
  filteredEmployees: Employee[] = [];
  query = '';
  statusFilter = 'ALL';
  loading = true;
  error = '';

  constructor() { this.route.queryParamMap.subscribe(params => { const status = params.get('status') || 'ALL'; this.statusFilter = this.statuses.includes(status as EmployeeStatus) ? status : 'ALL'; this.applyFilters(); }); this.load(); }
  load(): void {
    this.loading = true; this.error = '';
    this.api.employees().subscribe({ next: rows => { this.employees = rows; this.applyFilters(); this.loading = false; }, error: () => { this.loading = false; this.error = 'Employee records could not be loaded. Check that the HCM service is running and try again.'; } });
  }
  applyFilters(): void {
    const q = this.query.trim().toLowerCase();
    this.filteredEmployees = this.employees.filter(e => (this.statusFilter === 'ALL' || e.status === this.statusFilter) && (!q || `${e.firstName} ${e.lastName} ${e.employeeNumber} ${e.email} ${e.department} ${e.jobTitle}`.toLowerCase().includes(q)));
  }
  statusLabel(status: string): string { return status.replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, letter => letter.toUpperCase()); }
}
