import { Component, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService, EmployeeRequest } from '../../core/api.service';
import { HttpErrorResponse } from '@angular/common/http';

@Component({ selector: 'app-new-employee', standalone: true, imports: [FormsModule, RouterLink, NgIf], template: `
  <section><a routerLink="/employees" class="back-link">← Back to employees</a><p class="eyebrow">HCM JOINER MANAGEMENT</p><h1>Create new joiner</h1><p class="muted">Add the employee record used to coordinate onboarding across connected systems.</p>
    <div *ngIf="error" class="notice error" role="alert">{{error}}</div>
    <form class="panel form" (ngSubmit)="save()" #employeeForm="ngForm" novalidate>
      <h2>Personal details</h2><div class="grid"><label>Employee number <span class="required">*</span><input name="employeeNumber" [(ngModel)]="model.employeeNumber" required maxlength="30" autocomplete="off"></label><label>Email address <span class="required">*</span><input name="email" type="email" [(ngModel)]="model.email" required email maxlength="160" autocomplete="email"></label><label>First name <span class="required">*</span><input name="firstName" [(ngModel)]="model.firstName" required maxlength="80" autocomplete="given-name"></label><label>Last name <span class="required">*</span><input name="lastName" [(ngModel)]="model.lastName" required maxlength="80" autocomplete="family-name"></label><label>Phone number<input name="phoneNumber" type="tel" [(ngModel)]="model.phoneNumber" maxlength="30" autocomplete="tel"></label></div>
      <h2 class="form-subheading">Role and start date</h2><div class="grid"><label>Job title <span class="required">*</span><input name="jobTitle" [(ngModel)]="model.jobTitle" required maxlength="120"></label><label>Department <span class="required">*</span><input name="department" [(ngModel)]="model.department" required maxlength="120"></label><label>Employment type<select name="employmentType" [(ngModel)]="model.employmentType"><option>Permanent</option><option>Contract</option><option>Temporary</option></select></label><label>Join date <span class="required">*</span><input name="joinDate" type="date" [(ngModel)]="model.joinDate" required></label><label>Onboarding due date<input name="onboardingDueDate" type="date" [(ngModel)]="model.onboardingDueDate" [min]="model.joinDate || null"></label><label>Manager employee number<input name="managerEmployeeNumber" [(ngModel)]="model.managerEmployeeNumber" maxlength="30"></label></div>
      <div class="form-actions"><span class="muted"><span class="required">*</span> Required fields</span><button class="button button-dark" type="submit" [disabled]="saving || employeeForm.invalid">{{saving ? 'Creating…' : 'Create joiner'}}</button></div>
    </form>
  </section>` })
export class NewEmployeeComponent {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  model: EmployeeRequest = { employeeNumber: '', firstName: '', lastName: '', email: '', phoneNumber: '', jobTitle: '', department: '', employmentType: 'Permanent', joinDate: '', onboardingDueDate: '', managerEmployeeNumber: '' };
  saving = false;
  error = '';
  save(): void {
    if (this.saving) return;
    this.saving = true; this.error = '';
    const payload = Object.fromEntries(Object.entries(this.model).filter(([, value]) => value !== '')) as unknown as EmployeeRequest;
    this.api.createEmployee(payload).subscribe({ next: () => this.router.navigateByUrl('/employees'), error: (err: HttpErrorResponse) => { this.saving = false; const detail = err.error?.message || err.error?.detail; this.error = err.status === 0 ? 'The HCM service could not be reached. Check that it is running and try again.' : detail || (err.status === 400 || err.status === 409 ? 'The employee number may already exist, or one of the submitted details is invalid.' : 'The joiner could not be created. Check the details and try again.'); } });
  }
}
