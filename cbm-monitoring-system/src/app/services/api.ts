import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { map, Observable } from 'rxjs';
import { API_BASE_URL } from './api.config';
import {
  ApiResponse,
  AuditLog,
  DashboardAverages,
  DashboardSummary,
  DashboardUptime,
  Employee,
  ForgotPasswordRequest,
  IndustryBenchmark,
  LoginRequest,
  LoginResponse,
  Machine,
  PageResponse,
  PredictRequest,
  PredictResponse,
  ResetPasswordRequest,
  VerifyOtpRequest,
  ReportFile
} from './api.models';

export type { LoginRequest } from './api.models';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private readonly baseUrl = API_BASE_URL;

  constructor(private http: HttpClient) { }

  private unwrap<T>(fallback: T) {
    return map((response: ApiResponse<T>) => {
      if (!response.success) {
        throw new Error(response.message || 'Request failed');
      }
      return response.data ?? fallback;
    });
  }

  private emptyPage<T>(page = 0, size = 20): PageResponse<T> {
    return {
      content: [],
      page,
      size,
      totalElements: 0,
      totalPages: 0,
      last: true
    };
  }

  // ================= AUTH =================
  login(credentials: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<ApiResponse<LoginResponse>>(`${this.baseUrl}/auth/login`, credentials)
      .pipe(this.unwrap<LoginResponse>({ accessToken: '', tokenType: 'Bearer', roles: [] }));
  }

  forgotPassword(request: ForgotPasswordRequest): Observable<void> {
    return this.postVoid(`${this.baseUrl}/auth/forgot-password`, request);
  }

  verifyOtp(request: VerifyOtpRequest): Observable<void> {
    return this.postVoid(`${this.baseUrl}/auth/verify-otp`, request);
  }

  resetPassword(request: ResetPasswordRequest): Observable<void> {
    return this.postVoid(`${this.baseUrl}/auth/reset-password`, request);
  }

  // ================= DASHBOARD (ADMIN) =================
  getDashboardSummary(): Observable<DashboardSummary> {
    return this.http
      .get<ApiResponse<DashboardSummary>>(`${this.baseUrl}/admin/dashboard/summary`)
      .pipe(this.unwrap<DashboardSummary>({
        totalMachines: 0,
        optimalMachines: 0,
        warningMachines: 0,
        failureMachines: 0
      }));
  }

  getSystemAverages(): Observable<DashboardAverages> {
    return this.http
      .get<ApiResponse<DashboardAverages>>(`${this.baseUrl}/admin/dashboard/averages`)
      .pipe(this.unwrap<DashboardAverages>({ avgTemperature: 0, avgVibration: 0 }));
  }

  getUserAverages(): Observable<DashboardAverages> {
    return this.http
      .get<ApiResponse<DashboardAverages>>(`${this.baseUrl}/user/dashboard/averages`)
      .pipe(this.unwrap<DashboardAverages>({ avgTemperature: 0, avgVibration: 0 }));
  }

  getIndustryBenchmark(): Observable<IndustryBenchmark> {
    return this.http
      .get<ApiResponse<IndustryBenchmark>>(`${this.baseUrl}/admin/dashboard/industry-benchmark`)
      .pipe(this.unwrap<IndustryBenchmark>({
        avgTemperature: 0,
        avgVibration: 0,
        industryTemperature: 0,
        industryVibration: 0,
        status: 'UNKNOWN'
      }));
  }

  getSystemUptime(): Observable<DashboardUptime> {
    return this.http
      .get<ApiResponse<DashboardUptime>>(`${this.baseUrl}/admin/dashboard/uptime`)
      .pipe(this.unwrap<DashboardUptime>({ uptimePercentage: 0, totalMachines: 0, failedMachines: 0 }));
  }

  // ================= MACHINES =================
  getMachines(page = 0, size = 20): Observable<PageResponse<Machine>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http
      .get<ApiResponse<PageResponse<Machine>>>(`${this.baseUrl}/machines`, { params })
      .pipe(this.unwrap<PageResponse<Machine>>(this.emptyPage<Machine>(page, size)));
  }

  updateMachine(id: number, data: Partial<Machine>): Observable<Machine> {
    return this.http
      .put<ApiResponse<Machine>>(`${this.baseUrl}/machines/${id}`, data)
      .pipe(this.unwrap<Machine>({
        id,
        code: '',
        name: '',
        location: '',
        rpmRated: 0,
        temperatureLimit: 0,
        vibrationLimit: 0,
        status: 'OPTIMAL',
        statusSince: '',
        lastUpdated: '',
        createdAt: '',
        updatedAt: ''
      }));
  }

  // ================= USER PROFILE =================
  getProfile(): Observable<unknown> {
    return this.http.get<ApiResponse<unknown>>(`${this.baseUrl}/user/profile`).pipe(this.unwrap<unknown>({}));
  }

  updateProfile(username: string): Observable<void> {
    const params = new HttpParams().set('username', username);
    return this.http
      .put<ApiResponse<void>>(`${this.baseUrl}/user/profile`, {}, { params })
      .pipe(this.ensureVoid());
  }

  // ================= EMPLOYEES =================
  getEmployees(): Observable<Employee[]> {
    return this.http
      .get<ApiResponse<Employee[]>>(`${this.baseUrl}/employees`)
      .pipe(this.unwrap<Employee[]>([]));
  }

  // ================= PREDICTION =================
  predict(payload: PredictRequest): Observable<PredictResponse> {
    return this.http
      .post<ApiResponse<PredictResponse>>(`${this.baseUrl}/predict`, payload)
      .pipe(this.unwrap<PredictResponse>({ status: 'OPTIMAL', rule: 0, confidence: 0 }));
  }

  // ================= REPORTS =================
  getReports(): Observable<ReportFile[]> {
    return this.http
      .get<ApiResponse<ReportFile[]>>(`${this.baseUrl}/reports`)
      .pipe(this.unwrap<ReportFile[]>([]));
  }

  exportPredictionsCsv(machineId?: number): Observable<HttpResponse<Blob>> {
    let params = new HttpParams();
    if (machineId) {
      params = params.set('machineId', machineId);
    }
    return this.http.get(`${this.baseUrl}/admin/reports/predictions`, {
      observe: 'response',
      responseType: 'blob',
      params
    });
  }

  // Backend endpoint is currently missing; keep the API call centralized for the UI flow.
  uploadSensorFile(file: File): Observable<unknown> {
    const body = new FormData();
    body.append('file', file);
    return this.http
      .post<ApiResponse<unknown>>(`${this.baseUrl}/sensor-data/upload`, body)
      .pipe(this.unwrap<unknown>({}));
  }

  // Backend endpoint is currently missing; caller handles 404/403 as unavailable.
  getAuditLogs(page = 0, size = 10, filters: { username?: string; action?: string } = {}): Observable<PageResponse<AuditLog>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filters.username) {
      params = params.set('username', filters.username);
    }
    if (filters.action) {
      params = params.set('action', filters.action);
    }
    return this.http
      .get<ApiResponse<PageResponse<AuditLog>>>(`${this.baseUrl}/audit/logs`, { params })
      .pipe(this.unwrap<PageResponse<AuditLog>>(this.emptyPage<AuditLog>(page, size)));
  }

  private postVoid(url: string, body: unknown): Observable<void> {
    return this.http.post<ApiResponse<void>>(url, body).pipe(this.ensureVoid());
  }

  private ensureVoid() {
    return map((response: ApiResponse<void>) => {
      if (!response.success) {
        throw new Error(response.message || 'Request failed');
      }
      return undefined;
    });
  }
}
