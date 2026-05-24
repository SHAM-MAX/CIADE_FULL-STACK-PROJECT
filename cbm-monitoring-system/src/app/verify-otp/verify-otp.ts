import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize, Subject, takeUntil } from 'rxjs';
import { ApiService } from '../services/api';

@Component({
  selector: 'app-verify-otp',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './verify-otp.html',
  styleUrls: ['./verify-otp.css']
})
export class VerifyOtpComponent implements OnInit, OnDestroy {
  private readonly destroy$ = new Subject<void>();

  email = '';
  otp = '';
  isLoading = false;
  errorMessage = '';

  constructor(
    private api: ApiService,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.email = (this.route.snapshot.queryParamMap.get('email') || '').trim().toLowerCase();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  submit(): void {
    const email = this.email.trim().toLowerCase();
    const otp = this.otp.trim();
    if (!email || !otp) {
      this.errorMessage = 'Email and verification code are required';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    this.api.verifyOtp({ email, otp }).pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isLoading = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: () => this.router.navigate(['/reset-password'], { queryParams: { email, otp } }),
      error: (error) => {
        this.errorMessage = error?.error?.message || 'Invalid or expired verification code';
      }
    });
  }
}
