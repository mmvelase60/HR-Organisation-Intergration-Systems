import { Component, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { ApiService, Employee, Onboarding, OnboardingTask } from '../../core/api.service';
import { OnboardingComponent } from './onboarding.component';

@Component({ selector: 'app-onboarding-page', standalone: true, imports: [NgIf, RouterLink, OnboardingComponent], templateUrl: './onboarding-page.component.html', styleUrl: './onboarding-page.component.css' })
export class OnboardingPageComponent {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  employee?: Employee;
  onboarding?: Onboarding;
  tasks: OnboardingTask[] = [];
  loading = true;
  error = '';
  onboardingError = '';
  actionError = '';
  actionMessage = '';
  busy = false;
  private employeeNumber = '';

  constructor() {
    this.route.paramMap.pipe(switchMap(params => {
      this.employeeNumber = params.get('employeeNumber') || '';
      this.loading = true;
      return this.api.employee(this.employeeNumber);
    })).subscribe({ next: employee => { this.employee = employee; this.loading = false; this.loadOnboarding(); }, error: () => { this.loading = false; this.error = 'The employee record could not be loaded. Check the employee number and try again.'; } });
  }
  loadOnboarding(): void {
    this.onboardingError = '';
    this.api.onboarding(this.employeeNumber).pipe(switchMap(onboarding => forkJoin({ onboarding: of(onboarding), tasks: this.api.onboardingTasks(this.employeeNumber) }))).subscribe({ next: data => { this.onboarding = data.onboarding; this.tasks = data.tasks; }, error: err => { if (err.status === 404) { this.onboarding = undefined; this.tasks = []; } else this.onboardingError = 'Onboarding details could not be loaded. Try refreshing the page.'; } });
  }
  startOnboarding(date: string): void {
    if (!this.employee || !date || date < this.employee.joinDate || this.busy) { this.actionError = 'Choose a target date on or after the employee join date.'; return; }
    this.busy = true; this.actionError = ''; this.actionMessage = '';
    this.api.startOnboarding(this.employeeNumber, date).pipe(switchMap(() => forkJoin({ onboarding: this.api.onboarding(this.employeeNumber), tasks: this.api.onboardingTasks(this.employeeNumber) }))).subscribe({ next: data => { this.onboarding = data.onboarding; this.tasks = data.tasks; this.busy = false; this.actionMessage = 'Onboarding started successfully.'; }, error: err => { this.busy = false; this.actionError = err.error?.message || 'Onboarding could not be started. Check the date and try again.'; } });
  }
  updateTask(event: { task: OnboardingTask; status: 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'BLOCKED' }): void {
    if (this.busy) return;
    this.busy = true; this.actionError = ''; this.actionMessage = '';
    this.api.updateTask(this.employeeNumber, event.task.id, event.status).pipe(switchMap(() => forkJoin({ employee: this.api.employee(this.employeeNumber), onboarding: this.api.onboarding(this.employeeNumber), tasks: this.api.onboardingTasks(this.employeeNumber) }))).subscribe({ next: data => { this.employee = data.employee; this.onboarding = data.onboarding; this.tasks = data.tasks; this.busy = false; this.actionMessage = 'Checklist task updated.'; }, error: err => { this.busy = false; this.actionError = err.error?.message || 'The checklist task could not be updated.'; } });
  }
}
