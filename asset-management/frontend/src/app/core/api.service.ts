import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
export interface DashboardSummary { totalEmployees:number; joiners:number; onboarding:number; active:number; onHold:number; completedOnboarding:number; }
export interface Employee { employeeNumber:string; firstName:string; lastName:string; email:string; phoneNumber?:string; jobTitle:string; department:string; employmentType?:string; joinDate:string; onboardingDueDate?:string; status:string; managerEmployeeNumber?:string; }
@Injectable({providedIn:'root'}) export class ApiService { private http=inject(HttpClient); private base='http://localhost:8082/api/v1'; dashboard():Observable<DashboardSummary>{return this.http.get<DashboardSummary>(`${this.base}/dashboard`);} employees():Observable<Employee[]>{return this.http.get<Employee[]>(`${this.base}/employees`);} }
