import { ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize, Subject, takeUntil } from 'rxjs';
import { ApiService } from '../services/api';
import { ReportFile } from '../services/api.models';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reports.html',
  styleUrls: ['./reports.css']
})
export class ReportsComponent implements OnInit, OnDestroy {
  private readonly destroy$ = new Subject<void>();

  reports: ReportFile[] = [];
  searchTerm = '';
  isLoading = false;
  isExporting = false;
  errorMessage = '';

  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    this.loadReports();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  get filteredReports(): ReportFile[] {
    const term = this.searchTerm.trim().toLowerCase();
    const reports = Array.isArray(this.reports) ? this.reports : [];
    return term ? reports.filter((report) => (report.filename || '').toLowerCase().includes(term)) : reports;
  }

  loadReports() {
    this.isLoading = true;
    this.errorMessage = '';
    this.api.getReports().pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isLoading = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: (reports) => {
        this.reports = Array.isArray(reports) ? reports : [];
      },
      error: (error) => {
        this.errorMessage = error?.error?.message || 'Unable to load reports';
        this.reports = [];
      }
    });
  }

  exportPredictions() {
    this.isExporting = true;
    this.errorMessage = '';

    this.api.exportPredictionsCsv().pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isExporting = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: (response) => {
        const blob = response.body;
        if (!blob) {
          this.errorMessage = 'Export returned an empty file';
          return;
        }

        const disposition = response.headers.get('content-disposition') || '';
        const filename = disposition.match(/filename=([^;]+)/)?.[1] || `predictions_${new Date().toISOString().slice(0, 10)}.csv`;
        const url = URL.createObjectURL(blob);
        const anchor = document.createElement('a');
        anchor.href = url;
        anchor.download = filename.replaceAll('"', '');
        anchor.click();
        URL.revokeObjectURL(url);
      },
      error: (error) => {
        this.errorMessage = error?.status === 403
          ? 'CSV export is currently restricted to ADMIN on the backend.'
          : error?.error?.message || 'Unable to export predictions CSV';
      }
    });
  }
}
