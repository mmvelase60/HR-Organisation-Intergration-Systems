import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthSessionService } from './auth-session.service';

export const jwtInterceptor: HttpInterceptorFn = (request, next) => {
  const session = inject(AuthSessionService);
  const router = inject(Router);
  const isLoginRequest = request.url.endsWith('/auth/login');
  const token = isLoginRequest ? null : session.token();
  if (!isLoginRequest && !token) {
    void router.navigate(['/login'], { queryParams: { returnUrl: router.url } });
  }
  const authorizedRequest = token
    ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : request;

  return next(authorizedRequest).pipe(catchError(error => {
    if (error instanceof HttpErrorResponse && error.status === 401 && token) {
      session.clear();
      void router.navigate(['/login'], { queryParams: { returnUrl: router.url } });
    }
    return throwError(() => error);
  }));
};
