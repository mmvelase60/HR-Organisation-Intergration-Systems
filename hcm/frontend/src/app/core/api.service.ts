import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoginSession } from './auth-session.service';

export type EmployeeStatus = 'JOINER' | 'ONBOARDING' | 'ACTIVE' | 'ON_HOLD' | 'EXITED';
export type TaskStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'BLOCKED';

export interface DashboardSummary { totalEmployees: number; joiners: number; onboarding: number; active: number; onHold: number; completedOnboarding: number; }
export interface Employee { employeeNumber: string; firstName: string; lastName: string; email: string; phoneNumber?: string; jobTitle: string; department: string; employmentType?: string; joinDate: string; onboardingDueDate?: string; status: EmployeeStatus; managerEmployeeNumber?: string; }
export interface EmployeeRequest extends Omit<Employee, 'status'> {}
export interface Onboarding { id: number; status: string; startDate?: string; targetCompletionDate: string; completionPercentage: number; notes?: string; }
export interface OnboardingTask { id: number; taskName: string; ownerSystem: string; status: TaskStatus; externalReference?: string; notes?: string; completedAt?: string; }

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = 'http://localhost:8081/api/v1';

  login(username: string, password: string): Observable<LoginSession> {
    return this.http.post<LoginSession>(`${this.base}/auth/login`, { username, password });
  }
  dashboard(): Observable<DashboardSummary> { return this.http.get<DashboardSummary>(`${this.base}/dashboard`); }
  employees(): Observable<Employee[]> { return this.http.get<Employee[]>(`${this.base}/employees`); }
  employee(employeeNumber: string): Observable<Employee> { return this.http.get<Employee>(`${this.base}/employees/${encodeURIComponent(employeeNumber)}`); }
  employeesByStatus(status: EmployeeStatus): Observable<Employee[]> { return this.http.get<Employee[]>(`${this.base}/employees/status/${status}`); }
  createEmployee(employee: EmployeeRequest): Observable<Employee> { return this.http.post<Employee>(`${this.base}/employees`, employee); }
  updateEmployeeStatus(employeeNumber: string, status: EmployeeStatus): Observable<Employee> {
    return this.http.patch<Employee>(`${this.base}/employees/${encodeURIComponent(employeeNumber)}/status`, null, { params: new HttpParams().set('status', status) });
  }
  onboarding(employeeNumber: string): Observable<Onboarding> { return this.http.get<Onboarding>(`${this.base}/onboarding/${encodeURIComponent(employeeNumber)}`); }
  onboardingTasks(employeeNumber: string): Observable<OnboardingTask[]> { return this.http.get<OnboardingTask[]>(`${this.base}/onboarding/${encodeURIComponent(employeeNumber)}/tasks`); }
  startOnboarding(employeeNumber: string, targetCompletionDate: string): Observable<Onboarding> {
    return this.http.post<Onboarding>(`${this.base}/onboarding`, { employeeNumber, targetCompletionDate });
  }
  updateTask(employeeNumber: string, taskId: number, status: TaskStatus): Observable<OnboardingTask> {
    return this.http.patch<OnboardingTask>(`${this.base}/onboarding/${encodeURIComponent(employeeNumber)}/tasks/${taskId}`, null, { params: new HttpParams().set('status', status) });
  }
}
