import { Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { RoleGuard } from './guards/role.guard';

export const routes: Routes = [

  // 🔐 DEFAULT → LOGIN
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },

  // 🔓 LOGIN (NO SIDEBAR)
  {
    path: 'login',
    loadComponent: () =>
      import('./login/login').then(m => m.LoginComponent)
  },

  {
    path: 'forgot-password',
    loadComponent: () =>
      import('./forgot-password/forgot-password').then(m => m.ForgotPasswordComponent)
  },

  {
    path: 'verify-otp',
    loadComponent: () =>
      import('./verify-otp/verify-otp').then(m => m.VerifyOtpComponent)
  },

  {
    path: 'reset-password',
    loadComponent: () =>
      import('./reset-password/reset-password').then(m => m.ResetPasswordComponent)
  },

  // ================= ADMIN + USER DASHBOARD =================
  {
    path: 'dashboard',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['SUPER_ADMIN', 'ADMIN', 'ENGINEER', 'OPERATOR', 'CUSTOMER_USER'] },
    loadComponent: () =>
      import('./dashboard/dashboard').then(m => m.DashboardComponent)
  },

  {
    path: 'upload-data',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['SUPER_ADMIN', 'ADMIN'] },
    loadComponent: () =>
      import('./upload-data/upload-data').then(m => m.UploadDataComponent)
  },

  {
    path: 'employee-status',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['SUPER_ADMIN', 'ADMIN'] },
    loadComponent: () =>
      import('./employee-status/employee-status').then(m => m.EmployeeStatusComponent)
  },

  {
    path: 'audit-logs',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['SUPER_ADMIN', 'ADMIN'] },
    loadComponent: () =>
      import('./audit-logs/audit-logs').then(m => m.AuditLogsComponent)
  },

  // ================= USER =================
  {
    path: 'industry-data',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['SUPER_ADMIN', 'ADMIN', 'ENGINEER', 'OPERATOR', 'CUSTOMER_USER'] },
    loadComponent: () =>
      import('./industry-data/industry-data').then(m => m.IndustryDataComponent)
  },

  {
    path: 'testing-analysis',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['SUPER_ADMIN', 'ADMIN', 'ENGINEER', 'OPERATOR', 'CUSTOMER_USER'] },
    loadComponent: () =>
      import('./testing-analysis/testing-analysis').then(m => m.TestingAnalysisComponent)
  },

  {
    path: 'reports',
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['SUPER_ADMIN', 'ADMIN', 'ENGINEER'] },
    loadComponent: () =>
      import('./reports/reports').then(m => m.ReportsComponent)
  },

  {
    path: 'settings',
    canActivate: [AuthGuard],
    loadComponent: () =>
      import('./settings/settings').then(m => m.SettingsComponent)
  },

  // ❌ FALLBACK
  { path: '**', redirectTo: 'login' }
];
