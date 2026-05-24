import { ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize, Subject, takeUntil } from 'rxjs';
import { ApiService } from '../services/api';
import { Employee } from '../services/api.models';

@Component({
  selector: 'app-employee-status',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './employee-status.html',
  styleUrls: ['./employee-status.css']
})
export class EmployeeStatusComponent implements OnInit, OnDestroy {
  private readonly destroy$ = new Subject<void>();

  employees: Employee[] = [];
  isLoading = false;
  errorMessage = '';

  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    this.loadEmployees();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadEmployees() {
    this.isLoading = true;
    this.errorMessage = '';

    this.api.getEmployees().pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isLoading = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: (employees) => {
        this.employees = Array.isArray(employees) ? employees : [];
      },
      error: (error) => {
        this.errorMessage = error?.error?.message || 'Unable to load employees';
        this.employees = [];
      }
    });
  }
}
