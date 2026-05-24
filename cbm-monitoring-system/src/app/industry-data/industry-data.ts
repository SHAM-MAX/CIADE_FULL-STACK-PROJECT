import { ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize, Subject, takeUntil } from 'rxjs';
import { ApiService } from '../services/api';
import { IndustryBenchmark } from '../services/api.models';

@Component({
  selector: 'app-industry-data',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './industry-data.html',
  styleUrls: ['./industry-data.css']
})
export class IndustryDataComponent implements OnInit, OnDestroy {
  private readonly destroy$ = new Subject<void>();

  benchmark: IndustryBenchmark = this.emptyBenchmark();
  isLoading = false;
  errorMessage = '';

  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    this.isLoading = true;
    this.api.getIndustryBenchmark().pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isLoading = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: (benchmark) => {
        this.benchmark = this.normalizeBenchmark(benchmark);
      },
      error: (error) => {
        this.errorMessage = error?.status === 403
          ? 'Industry benchmark API is currently restricted to ADMIN on the backend.'
          : error?.error?.message || 'Unable to load industry benchmark data';
        this.benchmark = this.emptyBenchmark();
      }
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private normalizeBenchmark(benchmark: IndustryBenchmark | null): IndustryBenchmark {
    const fallback = this.emptyBenchmark();
    return {
      avgTemperature: this.safeNumber(benchmark?.avgTemperature),
      avgVibration: this.safeNumber(benchmark?.avgVibration),
      industryTemperature: this.safeNumber(benchmark?.industryTemperature, fallback.industryTemperature),
      industryVibration: this.safeNumber(benchmark?.industryVibration, fallback.industryVibration),
      status: benchmark?.status || fallback.status
    };
  }

  private emptyBenchmark(): IndustryBenchmark {
    return {
      avgTemperature: 0,
      avgVibration: 0,
      industryTemperature: 0,
      industryVibration: 0,
      status: 'UNKNOWN'
    };
  }

  private safeNumber(value: number | null | undefined, fallback = 0): number {
    return typeof value === 'number' && Number.isFinite(value) ? value : fallback;
  }
}
