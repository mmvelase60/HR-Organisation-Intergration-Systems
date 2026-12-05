import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { DOCUMENT } from '@angular/common';

export interface Course {
  id: number;
  code: string;
  title: string;
  category: string;
  description: string;
  durationHours: number;
  status: string;
  mandatory: boolean;
}

export interface Enrollment {
  id: number;
  employeeNumber: string;
  course: Course;
  status: string;
  progressPercent: number;
  dueAt?: string;
  certificateReference?: string;
  assignedAt: string;
  completedAt?: string;
}

interface ApiCredentials {
  username: string;
  password: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly document = inject(DOCUMENT);
  private readonly base = 'http://localhost:8083/api/v1';
  private readonly credentialsSubject = new BehaviorSubject<ApiCredentials | null>(this.readCredentials());
  readonly authenticated$ = this.credentialsSubject.asObservable();

  login(username: string, password: string): Observable<unknown> {
    const credentials = { username: username.trim(), password };
    this.document.defaultView?.sessionStorage.setItem('sita-varsity-api-credentials', JSON.stringify(credentials));
    this.credentialsSubject.next(credentials);
    return this.http.get(`${this.base}/courses`, { headers: this.headers() }).pipe(tap({ error: () => this.logout() }));
  }

  logout(): void {
    this.document.defaultView?.sessionStorage.removeItem('sita-varsity-api-credentials');
    this.credentialsSubject.next(null);
  }

  courses(): Observable<Course[]> {
    return this.http.get<Course[]>(`${this.base}/courses`, { headers: this.headers() });
  }

  createCourse(course: Omit<Course, 'id'>): Observable<Course> {
    return this.http.post<Course>(`${this.base}/courses`, course, { headers: this.headers() });
  }

  enrollments(): Observable<Enrollment[]> {
    return this.http.get<Enrollment[]>(`${this.base}/enrollments`, { headers: this.headers() });
  }

  employee(employeeNumber: string): Observable<Enrollment[]> {
    return this.http.get<Enrollment[]>(`${this.base}/enrollments/employee/${encodeURIComponent(employeeNumber.trim())}`, { headers: this.headers() });
  }

  enroll(employeeNumber: string, courseId: number, dueAt?: string): Observable<Enrollment> {
    const keyName = `sita-varsity-enrollment:${employeeNumber.trim().toUpperCase()}:${courseId}`;
    let idempotencyKey = this.document.defaultView?.sessionStorage.getItem(keyName);
    if (!idempotencyKey) {
      idempotencyKey = crypto.randomUUID();
      this.document.defaultView?.sessionStorage.setItem(keyName, idempotencyKey);
    }
    return this.http.post<Enrollment>(`${this.base}/enrollments`, { employeeNumber, courseId, dueAt: dueAt || null }, {
      headers: this.headers().set('Idempotency-Key', idempotencyKey)
    });
  }

  progress(id: number, percent: number): Observable<Enrollment> {
    return this.http.patch<Enrollment>(`${this.base}/enrollments/${id}/progress`, {}, {
      headers: this.headers(), params: { percent }
    });
  }

  private headers(): HttpHeaders {
    const credentials = this.credentialsSubject.value;
    if (!credentials) return new HttpHeaders();
    const token = btoa(`${credentials.username}:${credentials.password}`);
    return new HttpHeaders({ Authorization: `Basic ${token}` });
  }

  private readCredentials(): ApiCredentials | null {
    try {
      const raw = this.document.defaultView?.sessionStorage.getItem('sita-varsity-api-credentials');
      if (!raw) return null;
      const value = JSON.parse(raw) as ApiCredentials;
      return typeof value.username === 'string' && typeof value.password === 'string' ? value : null;
    } catch {
      return null;
    }
  }
}
