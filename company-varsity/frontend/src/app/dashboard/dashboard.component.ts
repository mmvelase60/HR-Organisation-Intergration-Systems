import { Component, inject } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { ApiService, Enrollment } from '../core/api.service';

@Component({
  standalone: true, imports: [NgFor, NgIf],
  template: `<section class="hero"><div><p class="eyebrow">SITA VARSITY</p><h1>Learning & Cyber Awareness</h1><p>Manage employee training, onboarding courses, mandatory learning and completion evidence.</p></div></section>
  <p class="error" *ngIf="error">{{error}}</p>
  <section class="cards"><article><small>Total Enrolments</small><strong>{{items.length}}</strong></article><article><small>In Progress</small><strong>{{count('IN_PROGRESS')}}</strong></article><article><small>Completed</small><strong>{{count('COMPLETED')}}</strong></article><article><small>Assigned</small><strong>{{count('ASSIGNED')}}</strong></article></section>
  <section class="panel"><h2>Onboarding training</h2><p class="muted">Demo employee <b>EMP10045</b> — the same employee used by HCM and Asset Management.</p><div class="row" *ngFor="let e of items"><div><b>{{e.course.title}}</b><small>{{e.course.code}} · {{e.course.category}}<span *ngIf="e.certificateReference"> · Certificate {{e.certificateReference}}</span></small></div><div class="progress"><span [style.width.%]="e.progressPercent"></span></div><b>{{e.progressPercent}}%</b><button *ngIf="e.progressPercent<100 && e.status!=='CANCELLED'" (click)="advance(e)" [disabled]="busyId===e.id">{{busyId===e.id?'Saving…':'Progress'}}</button><span class="badge">{{e.status}}</span></div><p *ngIf="!items.length" class="muted">No enrollments yet. Assign a course from the Courses page.</p></section>`
})
export class DashboardComponent {
  private readonly api = inject(ApiService);
  items: Enrollment[] = [];
  error = '';
  busyId: number | null = null;

  constructor() { this.load(); }

  count(status: string): number { return this.items.filter(item => item.status === status).length; }

  advance(enrollment: Enrollment): void {
    this.busyId = enrollment.id;
    this.api.progress(enrollment.id, Math.min(100, enrollment.progressPercent + 25)).subscribe({
      next: updated => { this.items = this.items.map(item => item.id === updated.id ? updated : item); this.busyId = null; },
      error: () => { this.error = 'Could not update course progress.'; this.busyId = null; }
    });
  }

  private load(): void {
    this.api.enrollments().subscribe({
      next: items => { this.items = items; this.error = ''; },
      error: () => this.error = 'Could not load enrollments. Check your API connection.'
    });
  }
}
