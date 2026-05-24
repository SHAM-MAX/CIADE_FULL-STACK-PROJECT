export type AppRole = 'SUPER_ADMIN' | 'ADMIN' | 'ENGINEER' | 'OPERATOR' | 'CUSTOMER_USER';
export type MachineStatus = 'OPTIMAL' | 'WARNING' | 'FAILURE';

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T | null;
  timestamp: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  roles: AppRole[];
  companyId?: number;
  companyName?: string;
}

export interface ForgotPasswordRequest {
  email: string;
}

export interface VerifyOtpRequest {
  email: string;
  otp: string;
}

export interface ResetPasswordRequest {
  email: string;
  otp: string;
  newPassword: string;
}

export interface DashboardSummary {
  totalMachines: number;
  optimalMachines: number;
  warningMachines: number;
  failureMachines: number;
}

export interface DashboardAverages {
  avgTemperature: number;
  avgVibration: number;
}

export interface DashboardUptime {
  uptimePercentage: number;
  totalMachines: number;
  failedMachines: number;
}

export interface IndustryBenchmark {
  avgTemperature: number;
  avgVibration: number;
  industryTemperature: number;
  industryVibration: number;
  status: string;
}

export interface Machine {
  id: number;
  code: string;
  name: string;
  location: string;
  rpmRated: number;
  temperatureLimit: number;
  vibrationLimit: number;
  status: MachineStatus;
  statusSince: string;
  lastUpdated: string;
  createdAt: string;
  updatedAt: string;
}

export interface Employee {
  id: number;
  username: string;
  name?: string;
  email?: string;
  bio?: string;
  role: AppRole;
  companyId?: number;
  companyName?: string;
  machineIds?: number[];
}

export interface PredictRequest {
  vibration: number;
  temp: number;
  rpm: number;
}

export interface PredictResponse {
  status: MachineStatus | string;
  rule: number;
  confidence: number;
}

export interface ReportFile {
  filename: string;
  date: string;
}

export interface AuditLog {
  id: number;
  action: string;
  username: string;
  details: string;
  timestamp: string;
}
