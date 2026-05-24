import { ChangeDetectorRef, Component, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { finalize, Subject, takeUntil } from 'rxjs';
import { ApiService } from '../services/api';

@Component({
  selector: 'app-upload-data',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './upload-data.html',
  styleUrls: ['./upload-data.css']
})
export class UploadDataComponent implements OnDestroy {
  private readonly destroy$ = new Subject<void>();

  selectedFile: File | null = null;
  isUploading = false;
  uploadMessage = '';
  errorMessage = '';

  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    this.selectedFile = input.files?.[0] || null;
    this.uploadMessage = '';
    this.errorMessage = '';
  }

  uploadFile() {
    if (!this.selectedFile) {
      this.errorMessage = 'Select a sensor data file first';
      return;
    }

    this.isUploading = true;
    this.uploadMessage = '';
    this.errorMessage = '';

    this.api.uploadSensorFile(this.selectedFile).pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isUploading = false;
        this.cdr.markForCheck();
      })
    ).subscribe({
      next: () => {
        this.uploadMessage = 'Sensor data uploaded successfully';
      },
      error: (error) => {
        this.errorMessage = error?.status === 404
          ? 'Multipart sensor upload endpoint is not available on the backend yet.'
          : error?.error?.message || 'Unable to upload sensor data file';
      }
    });
  }
}
