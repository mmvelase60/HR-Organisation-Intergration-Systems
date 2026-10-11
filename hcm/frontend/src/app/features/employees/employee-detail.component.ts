import { Component, inject } from '@angular/core';
import { DatePipe, NgIf } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { ApiService, Employee, Onboarding, OnboardingTask } from '../../core/api.service';
import { OnboardingComponent } from '../onboarding/onboarding.component';

@Component({ selector: 'app-employee-detail', standalone: true, imports: [DatePipe, NgIf, RouterLink, OnboardingComponent], templateUrl: './employee-detail.component.html', styleUrl: './employee-detail.component.css' })
export class EmployeeDetailComponent {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  employee?: Employee;
  onboarding?: Onboarding;
  tasks: OnboardingTask[] = [];
  loading = true;
  loadingOnboarding = false;
  error = '';
  onboardingError = '';
  actionError = '';
  actionMessage = '';
  actionBusy = false;
  statusBusy = false;
  private employeeNumber = '';

  constructor() {
    this.route.paramMap.pipe(switchMap(params => {
      this.employeeNumber = params.get('employeeNumber') || '';
      this.loading = true;
      this.error = '';
      return this.api.employee(this.employeeNumber);
    })).subscribe({ next: employee => { this.employee = employee; this.loading = false; this.loadOnboarding(); }, error: () => { this.loading = false; this.error = 'This employee record could not be found or the HCM service is unavailable.'; } });
  }
  loadOnboarding(): void {
    this.loadingOnboarding = true; this.onboardingError = '';
    this.api.onboarding(this.employeeNumber).pipe(switchMap(onboarding => forkJoin({ onboarding: of(onboarding), tasks: this.api.onboardingTasks(this.employeeNumber) }))).subscribe({ next: result => { this.onboarding = result.onboarding; this.tasks = result.tasks; this.loadingOnboarding = false; }, error: err => { this.loadingOnboarding = false; if (err.status === 404) { this.onboarding = undefined; this.tasks = []; } else this.onboardingError = 'Onboarding details could not be loaded. Try refreshing the page.'; } });
  }
  startOnboarding(date: string): void {
    if (!date) { this.actionError = 'Choose a target completion date to start onboarding.'; return; }
    if (date < (this.employee?.joinDate || '')) { this.actionError = 'The target completion date must be on or after the employee join date.'; return; }
    if (this.actionBusy) return;
    this.actionBusy = true; this.actionError = ''; this.actionMessage = '';
    this.api.startOnboarding(this.employeeNumber, date).pipe(switchMap(() => forkJoin({ employee: this.api.employee(this.employeeNumber), onboarding: this.api.onboarding(this.employeeNumber), tasks: this.api.onboardingTasks(this.employeeNumber) }))).subscribe({ next: data => { this.employee = data.employee; this.onboarding = data.onboarding; this.tasks = data.tasks; this.actionBusy = false; this.actionMessage = 'Onboarding started. The six checklist tasks are ready.'; }, error: err => { this.actionBusy = false; this.actionError = err.status === 409 ? 'Onboarding already exists for this employee. Refresh the record to view it.' : err.error?.message || 'Onboarding could not be started. Check the date and try again.'; } });
  }
  updateTask(task: OnboardingTask, status: string): void {
    if (this.actionBusy || !['PENDING', 'IN_PROGRESS', 'COMPLETED', 'BLOCKED'].includes(status)) return;
    this.actionBusy = true; this.actionError = ''; this.actionMessage = '';
    this.api.updateTask(this.employeeNumber, task.id, status as 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'BLOCKED').pipe(switchMap(() => forkJoin({ employee: this.api.employee(this.employeeNumber), onboarding: this.api.onboarding(this.employeeNumber), tasks: this.api.onboardingTasks(this.employeeNumber) }))).subscribe({ next: data => { this.employee = data.employee; this.onboarding = data.onboarding; this.tasks = data.tasks; this.actionBusy = false; this.actionMessage = 'Checklist task updated.'; }, error: err => { this.actionBusy = false; this.actionError = err.error?.message || 'The task status could not be updated. Try again.'; } });
  }
  changeEmployeeStatus(status: string): void {
    if (!this.employee || this.statusBusy || !['JOINER', 'ONBOARDING', 'ACTIVE', 'ON_HOLD', 'EXITED'].includes(status)) return;
    this.statusBusy = true;
    this.api.updateEmployeeStatus(this.employeeNumber, status as Employee['status']).subscribe({ next: employee => { this.employee = employee; this.statusBusy = false; }, error: err => { this.statusBusy = false; this.actionError = err.error?.message || 'The employee status could not be updated.'; } });
  }
  ownerLabel(owner: string): string { return owner.replaceAll('_', ' '); }
  statusLabel(status: string): string { return status.replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, letter => letter.toUpperCase()); }
}
