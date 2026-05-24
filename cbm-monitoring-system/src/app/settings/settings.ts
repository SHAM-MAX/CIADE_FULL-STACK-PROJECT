import { ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize, Subject, takeUntil } from 'rxjs';
import { ApiService } from '../services/api'; // Ensure this points to your ApiService

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './settings.html',
  styleUrls: ['./settings.css']
})
export class SettingsComponent implements OnInit, OnDestroy {
  private readonly destroy$ = new Subject<void>();

  // 1. Data Containers
  user: any = {};
  
  // 2. UI State Variables (These were missing!)
  activeTab: string = 'profile'; 
  isLoading: boolean = false;
  isSaving: boolean = false;

  // 3. Form Data
  security = {
    currentPassword: '',
    newPassword: '',
    confirmPassword: ''
  };

  notifications = {
    emailAlerts: true,
    smsAlerts: false,
    weeklyReport: true
  };

  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    // Fetch real data from Backend
    this.api.getProfile().pipe(takeUntil(this.destroy$)).subscribe({
      next: (data) => {
        this.user = data && typeof data === 'object' ? data : {};
        // Backend sends roles as an array, we show the first one
        this.user.role = this.user.roles && this.user.roles.length > 0 ? this.user.roles[0].name : 'User';
      },
      error: (err) => console.error('Failed to load profile', err)
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  // Switch Tabs (Profile <-> Security)
  switchTab(tab: string) {
    this.activeTab = tab;
  }

  // Update Profile (Calls Java Backend)
  saveChanges() {
    this.isLoading = true;
    
    // The backend endpoint currently only supports updating the username
    this.api.updateProfile(this.user.username).pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isLoading = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: () => {
        alert('Profile updated successfully!');
      },
      error: (err) => {
        console.error(err);
        alert('Failed to update profile.');
      }
    });
  }

  // Update Password (Mock for now, as backend endpoint is not ready)
  updatePassword() {
    if (this.security.newPassword !== this.security.confirmPassword) {
      alert('New passwords do not match!');
      return;
    }

    this.isSaving = true;

    // Simulate API call
    setTimeout(() => {
      this.isSaving = false;
      alert('Password updated! (This is a simulation until backend adds password change endpoint)');
      this.security = { currentPassword: '', newPassword: '', confirmPassword: '' };
    }, 1500);
  }
}
