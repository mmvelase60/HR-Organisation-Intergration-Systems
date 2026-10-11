import { Component, EventEmitter, Input, Output } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Employee, Onboarding, OnboardingTask, TaskStatus } from '../../core/api.service';

@Component({ selector: 'app-onboarding', standalone: true, imports: [DatePipe, NgFor, NgIf, FormsModule], templateUrl: './onboarding.component.html', styleUrl: './onboarding.component.css' })
export class OnboardingComponent {
  @Input({ required: true }) employee!: Employee;
  @Input() onboarding?: Onboarding;
  @Input() tasks: OnboardingTask[] = [];
  @Input() loading = false;
  @Input() error = '';
  @Input() actionError = '';
  @Input() actionMessage = '';
  @Input() busy = false;
  @Output() readonly start = new EventEmitter<string>();
  @Output() readonly taskStatusChange = new EventEmitter<{ task: OnboardingTask; status: TaskStatus }>();
  targetDate = '';

  get completedCount(): number { return this.tasks.filter(task => task.status === 'COMPLETED').length; }
  get progress(): number { return Math.max(0, Math.min(100, this.onboarding?.completionPercentage ?? 0)); }
  get taskStatuses(): TaskStatus[] { return ['PENDING', 'IN_PROGRESS', 'BLOCKED', 'COMPLETED']; }
  statusLabel(status: string): string { return status.replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, letter => letter.toUpperCase()); }
  ownerLabel(owner: string): string { return owner.replaceAll('_', ' '); }
  startOnboarding(): void {
    if (!this.targetDate || this.targetDate < this.employee.joinDate || this.busy) return;
    this.start.emit(this.targetDate);
  }
  setTaskStatus(task: OnboardingTask, status: string): void {
    if (this.busy || !this.taskStatuses.includes(status as TaskStatus) || task.status === status) return;
    this.taskStatusChange.emit({ task, status: status as TaskStatus });
  }
}
