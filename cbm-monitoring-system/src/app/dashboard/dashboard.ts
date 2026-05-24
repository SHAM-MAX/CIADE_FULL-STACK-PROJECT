import { ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { catchError, finalize, forkJoin, Observable, of, Subject, takeUntil } from 'rxjs';
import { ApiService } from '../services/api';
import { AppRole, DashboardAverages, DashboardSummary, DashboardUptime, Machine, PageResponse } from '../services/api.models';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrls: ['./dashboard.css']
})
export class DashboardComponent implements OnInit, OnDestroy {
  private readonly destroy$ = new Subject<void>();

  summary: DashboardSummary = {
    totalMachines: 0,
    optimalMachines: 0,
    warningMachines: 0,
    failureMachines: 0
  };

  uptime: DashboardUptime = {
    uptimePercentage: 0,
    totalMachines: 0,
    failedMachines: 0
  };

  averages: DashboardAverages = {
    avgTemperature: 0,
    avgVibration: 0
  };

  machines: Machine[] = [];
  isLoading = false;
  errorMessage = '';
  role: AppRole | '' = '';

  constructor(
    private api: ApiService,
    private auth: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.role = this.auth.role;
    this.loadDashboard();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadDashboard() {
    this.isLoading = true;
    this.errorMessage = '';

    const isAdminDashboard = this.role === 'SUPER_ADMIN' || this.role === 'ADMIN';
    const averagesRequest = isAdminDashboard ? this.api.getSystemAverages() : this.api.getUserAverages();
    const emptyMachinePage = this.emptyMachinePage(0, 100);
    const summaryRequest: Observable<DashboardSummary | PageResponse<Machine>> = isAdminDashboard
      ? this.api.getDashboardSummary()
      : this.api.getMachines(0, 100);
    const uptimeRequest: Observable<DashboardUptime | PageResponse<Machine>> = isAdminDashboard
      ? this.api.getSystemUptime()
      : this.api.getMachines(0, 100);

    forkJoin({
      summary: summaryRequest.pipe(catchError((error) => this.fallbackForDashboardLeg(error, isAdminDashboard ? this.emptySummary() : emptyMachinePage))),
      uptime: uptimeRequest.pipe(catchError((error) => this.fallbackForDashboardLeg(error, isAdminDashboard ? this.emptyUptime() : emptyMachinePage))),
      averages: averagesRequest.pipe(catchError((error) => this.fallbackForDashboardLeg(error, this.emptyAverages()))),
      machines: this.api.getMachines(0, 20).pipe(catchError((error) => this.fallbackForDashboardLeg(error, this.emptyMachinePage(0, 20))))
    }).pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isLoading = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: (response) => {
        const machinePage = response.machines;
        this.machines = Array.isArray(machinePage?.content) ? machinePage.content : [];

        if (isAdminDashboard) {
          this.summary = this.normalizeSummary(response.summary as DashboardSummary | null);
          this.uptime = this.normalizeUptime(response.uptime as DashboardUptime | null);
        } else {
          const machines = Array.isArray((response.summary as PageResponse<Machine> | null)?.content)
            ? (response.summary as PageResponse<Machine>).content
            : [];
          this.summary = this.buildSummary(machines);
          this.uptime = {
            uptimePercentage: this.summary.totalMachines
              ? ((this.summary.totalMachines - this.summary.failureMachines) / this.summary.totalMachines) * 100
              : 0,
            totalMachines: this.summary.totalMachines,
            failedMachines: this.summary.failureMachines
          };
        }

        this.averages = this.normalizeAverages(response.averages);
      },
      error: (error) => {
        this.errorMessage = error?.error?.message || 'Unable to load dashboard data';
      }
    });
  }

  private buildSummary(machines: Machine[]): DashboardSummary {
    const safeMachines = Array.isArray(machines) ? machines : [];
    return {
      totalMachines: safeMachines.length,
      optimalMachines: safeMachines.filter((machine) => machine.status === 'OPTIMAL').length,
      warningMachines: safeMachines.filter((machine) => machine.status === 'WARNING').length,
      failureMachines: safeMachines.filter((machine) => machine.status === 'FAILURE').length
    };
  }

  private fallbackForDashboardLeg<T>(error: unknown, fallback: T) {
    if (!this.errorMessage) {
      this.errorMessage = this.readErrorMessage(error, 'Some dashboard data could not be loaded');
    }
    return of(fallback);
  }

  private readErrorMessage(error: unknown, fallback: string): string {
    if (typeof error === 'object' && error !== null && 'error' in error) {
      const maybeHttpError = error as { error?: { message?: string }; message?: string };
      return maybeHttpError.error?.message || maybeHttpError.message || fallback;
    }
    return fallback;
  }

  private emptySummary(): DashboardSummary {
    return {
      totalMachines: 0,
      optimalMachines: 0,
      warningMachines: 0,
      failureMachines: 0
    };
  }

  private emptyUptime(): DashboardUptime {
    return {
      uptimePercentage: 0,
      totalMachines: 0,
      failedMachines: 0
    };
  }

  private emptyAverages(): DashboardAverages {
    return {
      avgTemperature: 0,
      avgVibration: 0
    };
  }

  private emptyMachinePage(page: number, size: number): PageResponse<Machine> {
    return {
      content: [],
      page,
      size,
      totalElements: 0,
      totalPages: 0,
      last: true
    };
  }

  private normalizeSummary(summary: DashboardSummary | null): DashboardSummary {
    return {
      totalMachines: this.safeNumber(summary?.totalMachines),
      optimalMachines: this.safeNumber(summary?.optimalMachines),
      warningMachines: this.safeNumber(summary?.warningMachines),
      failureMachines: this.safeNumber(summary?.failureMachines)
    };
  }

  private normalizeUptime(uptime: DashboardUptime | null): DashboardUptime {
    return {
      uptimePercentage: this.safeNumber(uptime?.uptimePercentage),
      totalMachines: this.safeNumber(uptime?.totalMachines),
      failedMachines: this.safeNumber(uptime?.failedMachines)
    };
  }

  private normalizeAverages(averages: DashboardAverages | null): DashboardAverages {
    return {
      avgTemperature: this.safeNumber(averages?.avgTemperature),
      avgVibration: this.safeNumber(averages?.avgVibration)
    };
  }

  private safeNumber(value: number | null | undefined): number {
    return typeof value === 'number' && Number.isFinite(value) ? value : 0;
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'OPTIMAL': return 'bg-success bg-opacity-25 text-success border border-success';
      case 'WARNING': return 'bg-warning bg-opacity-25 text-warning border border-warning';
      case 'FAILURE': return 'bg-danger bg-opacity-25 text-danger border border-danger';
      default: return 'bg-secondary text-muted';
    }
  }
}
