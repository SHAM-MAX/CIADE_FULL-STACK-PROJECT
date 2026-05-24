import { ChangeDetectorRef, Component, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize, Subject, takeUntil } from 'rxjs';
import { ApiService } from '../services/api';
import { PredictResponse } from '../services/api.models';

@Component({
  selector: 'app-testing-analysis',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './testing-analysis.html',
  styleUrls: ['./testing-analysis.css']
})
export class TestingAnalysisComponent implements OnDestroy {
  private readonly destroy$ = new Subject<void>();

  isAnalyzing = false;
  motorId = 'MTR-2024-X1';
  vibration = 4.2;
  temperature = 65;
  rpm = 1750;
  result: PredictResponse | null = null;
  errorMessage = '';

  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  runAnalysis() {
    this.isAnalyzing = true;
    this.result = null;
    this.errorMessage = '';

    this.api.predict({
      vibration: this.vibration,
      temp: this.temperature,
      rpm: this.rpm
    }).pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isAnalyzing = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: (result) => {
        this.result = result;
      },
      error: (error) => {
        this.errorMessage = error?.error?.message || 'Unable to run diagnosis';
      }
    });
  }

  get showResult(): boolean {
    return !!this.result;
  }

  get statusClass(): string {
    switch (this.result?.status) {
      case 'CRITICAL':
      case 'FAILURE':
        return 'alert-danger border-danger text-danger';
      case 'WARNING':
        return 'alert-warning border-warning text-warning';
      default:
        return 'alert-success border-success text-success';
    }
  }
}
