import { Component, inject } from '@angular/core';
import { NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Course } from '../core/api.service';

@Component({
  standalone: true, imports: [NgFor, NgIf, FormsModule],
  template: `<section class="panel">
    <div class="section-head"><div><p class="eyebrow">LEARNING CATALOGUE</p><h1>Courses</h1></div><span>{{courses.length}} courses</span></div>
    <p class="error" *ngIf="error">{{error}}</p>
    <div class="course-grid"><article class="course" *ngFor="let c of courses">
      <span class="badge">{{c.category}}</span><h2>{{c.title}}</h2><p>{{c.description}}</p>
      <div class="meta"><span>{{c.durationHours}} hours</span><span>{{c.mandatory?'Mandatory':'Optional'}}</span></div>
      <div class="enroll"><input [(ngModel)]="employeeByCourse[c.id]" [name]="'employee-' + c.id" placeholder="Employee number" aria-label="Employee number">
        <input type="date" [(ngModel)]="dueByCourse[c.id]" [name]="'due-' + c.id" aria-label="Due date">
        <button (click)="enroll(c)" [disabled]="busyCourseId===c.id">{{busyCourseId===c.id?'Assigning…':'Assign course'}}</button></div>
    </article></div>
  </section>`
})
export class CoursesComponent {
  private readonly api = inject(ApiService);
  courses: Course[] = [];
  employeeByCourse: Record<number, string> = {};
  dueByCourse: Record<number, string> = {};
  busyCourseId: number | null = null;
  error = '';

  constructor() { this.load(); }

  enroll(course: Course): void {
    const employeeNumber = (this.employeeByCourse[course.id] || '').trim();
    if (!employeeNumber) { this.error = 'Enter an employee number before assigning a course.'; return; }
    this.error = '';
    this.busyCourseId = course.id;
    this.api.enroll(employeeNumber, course.id, this.dueByCourse[course.id]).subscribe({
      next: () => { this.busyCourseId = null; this.error = `${course.title} assigned to ${employeeNumber}.`; },
      error: err => { this.busyCourseId = null; this.error = err.status === 409 ? 'This employee is already enrolled in that course.' : 'Course assignment failed. Check the employee number and API connection.'; }
    });
  }

  private load(): void {
    this.api.courses().subscribe({
      next: courses => this.courses = courses.filter(course => course.status === 'ACTIVE'),
      error: () => this.error = 'Could not load the course catalogue.'
    });
  }
}
