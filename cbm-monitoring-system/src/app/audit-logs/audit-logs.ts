import { ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize, Subject, takeUntil } from 'rxjs';
import { ApiService } from '../services/api';
import { AuditLog, PageResponse } from '../services/api.models';

@Component({
  selector: 'app-audit-logs',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './audit-logs.html',
  styleUrls: ['./audit-logs.css']
})
export class AuditLogsComponent implements OnInit, OnDestroy {
  private readonly destroy$ = new Subject<void>();

  logs: AuditLog[] = [];
  page: PageResponse<AuditLog> | null = null;
  pageIndex = 0;
  pageSize = 10;
  usernameFilter = '';
  actionFilter = '';
  isLoading = false;
  errorMessage = '';

  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    this.loadLogs();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadLogs(page = this.pageIndex) {
    this.pageIndex = page;
    this.isLoading = true;
    this.errorMessage = '';

    this.api.getAuditLogs(this.pageIndex, this.pageSize, {
      username: this.usernameFilter.trim() || undefined,
      action: this.actionFilter.trim() || undefined
    }).pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isLoading = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: (pageResponse) => {
        this.page = this.normalizePage(pageResponse);
        this.logs = this.page.content;
      },
      error: (error) => {
        this.errorMessage = error?.status === 404
          ? 'Audit logs API is not available on the backend yet.'
          : error?.error?.message || 'Unable to load audit logs';
        this.page = this.emptyPage();
        this.logs = [];
      }
    });
  }

  get totalPages(): number {
    return this.page?.totalPages || 0;
  }

  private normalizePage(pageResponse: PageResponse<AuditLog> | null): PageResponse<AuditLog> {
    if (!pageResponse) {
      return this.emptyPage();
    }

    return {
      content: Array.isArray(pageResponse.content) ? pageResponse.content : [],
      page: Number.isFinite(pageResponse.page) ? pageResponse.page : this.pageIndex,
      size: Number.isFinite(pageResponse.size) ? pageResponse.size : this.pageSize,
      totalElements: Number.isFinite(pageResponse.totalElements) ? pageResponse.totalElements : 0,
      totalPages: Number.isFinite(pageResponse.totalPages) ? pageResponse.totalPages : 0,
      last: pageResponse.last ?? true
    };
  }

  private emptyPage(): PageResponse<AuditLog> {
    return {
      content: [],
      page: this.pageIndex,
      size: this.pageSize,
      totalElements: 0,
      totalPages: 0,
      last: true
    };
  }
}
