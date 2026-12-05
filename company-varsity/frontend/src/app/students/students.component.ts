import { Component, inject } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Enrollment } from '../core/api.service';

@Component({
  standalone: true, imports: [FormsModule, NgFor, NgIf, DatePipe],
  template: `<section class="panel"><p class="eyebrow">EMPLOYEE LEARNING</p><h1>Employee Training</h1>
    <div class="search"><input [(ngModel)]="employeeNumber" placeholder="Employee number e.g. EMP10045" aria-label="Employee number"><button (click)="search()" [disabled]="loading">{{loading?'Loading…':'View Training'}}</button></div>
    <p class="error" *ngIf="error">{{error}}</p>
    <div *ngIf="searched"><div class="row" *ngFor="let e of items"><div><b>{{e.course.title}}</b><small>{{e.course.code}} · Due {{e.dueAt ? (e.dueAt | date:'dd MMM yyyy') : 'No due date'}}<span *ngIf="e.certificateReference"> · Certificate {{e.certificateReference}}</span></small></div><div class="progress"><span [style.width.%]="e.progressPercent"></span></div><b>{{e.progressPercent}}%</b><span class="badge">{{e.status}}</span></div><p *ngIf="!items.length" class="muted">No training records found.</p></div>
  </section>`
})
export class StudentsComponent {
  private readonly api = inject(ApiService);
  employeeNumber = 'EMP10045';
  items: Enrollment[] = [];
  searched = false;
  loading = false;
  error = '';

  search(): void {
    if (!this.employeeNumber.trim()) { this.error = 'Enter an employee number.'; return; }
    this.error = '';
    this.loading = true;
    this.api.employee(this.employeeNumber).subscribe({
      next: items => { this.items = items; this.searched = true; this.loading = false; },
      error: () => { this.error = 'Could not load this employee’s training.'; this.loading = false; }
    });
  }
}
