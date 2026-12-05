import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgIf } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, NgIf],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  username = '';
  password = '';
  error = '';
  busy = false;

  submit(): void {
    if (this.busy || !this.username.trim() || !this.password) return;
    this.busy = true;
    this.error = '';
    this.auth.login(this.username.trim(), this.password).subscribe({
      next: () => {
        const requestedUrl = this.route.snapshot.queryParamMap.get('returnUrl') ?? '/dashboard';
        const safeUrl = requestedUrl.startsWith('/') && !requestedUrl.startsWith('//') ? requestedUrl : '/dashboard';
        void this.router.navigateByUrl(safeUrl);
      },
      error: response => {
        this.error = response.status === 401
          ? 'That username or password did not match. Try again.'
          : 'We could not sign you in. Check that the HCM service is available and try again.';
        this.busy = false;
      }
    });
  }
}
