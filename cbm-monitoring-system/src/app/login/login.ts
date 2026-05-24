import { ChangeDetectorRef, Component, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { RouterLink } from '@angular/router';
import { finalize, Subject, takeUntil } from 'rxjs';
import { ApiService, LoginRequest } from '../services/api';
import { AuthService } from '../services/auth.service';
import { UserService } from '../services/user';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrls: ['./login.css']
})
export class LoginComponent implements OnDestroy {
  private readonly destroy$ = new Subject<void>();

  credentials: LoginRequest = {
    email: '',
    password: ''
  };

  isLoading = false;
  errorMessage = '';

  constructor(
    private api: ApiService,
    private router: Router,
    private userService: UserService,
    private auth: AuthService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onLogin(): void {
    if (!this.credentials.email || !this.credentials.password) {
      this.errorMessage = 'Email and password are required';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
    localStorage.clear();

    this.api.login(this.credentials).pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isLoading = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: (response) => {
        const role = response.roles?.[0];
        if (!response.accessToken || !role) {
          this.errorMessage = 'Invalid server response';
          return;
        }

        this.auth.setLoginSession(response, this.credentials.email);
        this.userService.setUser({ name: this.credentials.email, role });
        this.router.navigate(['/dashboard']);
      },
      error: (error) => {
        this.errorMessage = error?.error?.message || 'Invalid email or password';
      }
    });
  }
}
